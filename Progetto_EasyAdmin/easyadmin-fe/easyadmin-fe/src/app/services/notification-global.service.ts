import { inject, Injectable } from '@angular/core';
import { WebsocketService } from './websocket.service';
import { LoginService } from './login.service';
import { Subject, Observable, BehaviorSubject, tap, map } from 'rxjs';
import { NotificationService } from './notification.service';
import { NotificationResponse } from '../model/notification/notification-response.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationGlobalService {

  private websocketService = inject(WebsocketService);
  private loginService = inject(LoginService);
  private notificationService = inject(NotificationService);

  private notificationSubject = new Subject<NotificationResponse>();
  public newGlobalNotifications$: Observable<NotificationResponse> = this.notificationSubject.asObservable();

  private allNotificationsSubject = new BehaviorSubject<NotificationResponse[]>([]);
  public allNotifications$ = this.allNotificationsSubject.asObservable();

  private unreadCountSubject = new BehaviorSubject<number>(0);
  public unreadCount$ = this.unreadCountSubject.asObservable();


  private hasSubscribed = false;

  constructor() {
    this.subscribeIfNeeded();
  }

  public subscribeIfNeeded(): void {

    const user = this.loginService.getUserInfo();
    if (user && user.idUser && !this.hasSubscribed) {

      this.websocketService.subscribeToNotifications(user.role !== "EMPLOYEE" ? 0 : user.idUser);
      this.hasSubscribed = true;

      this.websocketService.newNotifications$.subscribe(notification => {
        this.notificationSubject.next(notification);
        this.addNotification(notification);
      })

      this.notificationService.getAllUnreadNotifications(user.role !== "EMPLOYEE" ? 0 : user.idUser).subscribe(
        unread => {
          this.allNotificationsSubject.next(unread);
          this.unreadCountSubject.next(unread.length);
        }
      )
    }
  }

  public unsubscribe(ticketId: number) {
    this.hasSubscribed = false;
    this.websocketService.disconnectTicketChannel(ticketId)
    console.log("Disconnesso dal canale di notiiche numero : " + ticketId);
  }

  private addNotification(notification: NotificationResponse) {
    const current = this.allNotificationsSubject.value;
    const updated = [notification, ...current];
    this.allNotificationsSubject.next(updated);
    this.unreadCountSubject.next(updated.filter(n => !n.read).length);
  }

  public markNotificationAsRead(id: number) {
    const current = this.allNotificationsSubject.value.map(n =>
      n.id === id ? { ...n, read: true } : n
    );
    this.allNotificationsSubject.next(current);
    this.unreadCountSubject.next(current.filter(n => !n.read).length);
  }

  public markAllNotificationOfTicketAsRead(idTicket: number) {
    console.log("Notifiche viste del Ticket: ", idTicket)
    const current = this.allNotificationsSubject.value;
    let changed = false;

    const updated = current.map(n => {
      if (n.ticketId === idTicket && !n.read) {
        changed = true;
        return { ...n, read: true };
      }
      return n;
    });

    this.notificationService.markAllOfTicket(idTicket).subscribe({
      next: () => {
        if (changed) {
          this.allNotificationsSubject.next(updated);
          this.unreadCountSubject.next(updated.filter(n => !n.read).length);
        }
      }
    })

  }


  public markAllAsRead() {
    const current = this.allNotificationsSubject.value.map(n => ({ ...n, read: true }));
    this.allNotificationsSubject.next(current);
  }

  public getUnreadCount(): number {
    return this.allNotificationsSubject.value.filter(n => !n.read).length;
  }

  public getUnreadTicketIds$(): Observable<number[]> {
    const user = this.loginService.getUserInfo();
    return this.notificationService.getAllUnreadNotifications(user.role !== "EMPLOYEE" ? 0 : user.idUser)
      .pipe(
        tap(unread => {
          this.allNotificationsSubject.next(unread);
          this.unreadCountSubject.next(unread.length);
        }),
        map(unread => [...new Set(unread.map(n => n.ticketId))])
      );
  }


}
