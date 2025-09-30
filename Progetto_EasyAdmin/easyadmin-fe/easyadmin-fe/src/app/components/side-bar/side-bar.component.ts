import { Component, inject } from '@angular/core';
import { InputSwitchModule } from 'primeng/inputswitch';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { TagModule } from 'primeng/tag';
import { ButtonModule } from 'primeng/button';
import { BadgeModule } from 'primeng/badge';
import { OverlayBadgeModule } from 'primeng/overlaybadge';
import { LoginService } from '../../services/login.service';
import { UtilsService } from '../../utils/utils.serivce';
import { UserService } from '../../services/user.service';
import { NotificationGlobalService } from '../../services/notification-global.service';
import { Subscription } from 'rxjs';
import { WebsocketService } from '../../services/websocket.service';
import { NotificationService } from '../../services/notification.service';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-side-bar',
  imports: [InputSwitchModule, FormsModule, ButtonModule, TagModule, ToastModule, BadgeModule, OverlayBadgeModule],
  templateUrl: './side-bar.component.html',
  styleUrl: './side-bar.component.css',
  providers: [MessageService]
})
export class SideBarComponent {
  private notificationGlobalService = inject(NotificationGlobalService);
  private notificationService = inject(NotificationService);
  private loginService = inject(LoginService);
  private userService = inject(UserService);
  private websocketService = inject(WebsocketService);
  private messageService = inject(MessageService);

  private notificationSubscription: Subscription | null = null;
  public areNotification: boolean = false;
  numberNotifications: number = 0;

  darkMode: boolean = false;
  userRole: string = '';
  userId: number = 0;
  user: any = null;

  adminMenu = [
    { label: 'Users', route: '../user', icon: 'pi pi-user' },
    { label: 'Assets', route: '../asset', icon: 'pi pi-database' }
  ];

  employeeMenu = [
    { label: 'MyAssets', route: '../asset', icon: 'pi pi-database' },
    { label: 'MyProfile', route: '../user', icon: 'pi pi-user' }
  ];



  idForNotification: number = 0;

  constructor(private router: Router) { }

  ngOnInit(): void {
    this.getUserRoleAndId();
    this.loadUserInfo();

    this.notificationGlobalService.subscribeIfNeeded();

    this.notificationSubscription = this.notificationGlobalService.newGlobalNotifications$.subscribe(notification => {
      console.log(notification.changeCode)
      switch (notification.changeCode) {
        case "RISOLTO": {
          this.messageService.add({
            severity: 'success',
            summary: 'Ticket chiuso',
            detail: `[ ${notification.ticketName} ]: Il seguente ticket è stato chiuso}`
          });
          break;
        }
        case "RIFIUTATO": {
          this.messageService.add({
            severity: 'danger',
            summary: 'Ticket rifiutato',
            detail: `[ ${notification.ticketName} ]: Il seguente ticket è stato rifiutato}`
          });
          break;
        }
        case "APERTO": {
          this.messageService.add({
            severity: 'success',
            summary: 'Nuovo Ticket',
            detail: `[ ${notification.ticketName} ]: Nuovo Ticket}`
          });
          break;
        }
        default: {
          if (notification.note !== null) {
            this.messageService.add({
              severity: 'info',
              summary: 'Nuovo messaggio',
              detail: `[ ${notification.ticketName} ]: ${notification.note}`
            });
          } else {
            this.messageService.add({
              severity: 'success',
              summary: 'Ticket accettato',
              detail: `[ ${notification.ticketName} ]: Il seguente ticket è stato accettato`
            });
          }

        }

      }

    });

    this.notificationGlobalService.unreadCount$.subscribe(count => {
      this.numberNotifications = count;
      this.areNotification = count > 0;
    });
  }


  ngOnDestroy(): void {
    this.notificationSubscription?.unsubscribe();
  }


  navigateTo(path: string) {
    this.router.navigate([path]);
  }

  loadUserInfo() {
    let userInfo = sessionStorage.getItem("User-Sidebar")
    if (userInfo) {
      this.user = userInfo ? JSON.parse(userInfo) : null
      return;
    }

    this.userService.getUserById(this.userId).subscribe({
      next: (response) => {
        this.user = response.user;
        sessionStorage.setItem("User-Sidebar", JSON.stringify(response.user));
        return response.user;
      }, error: (err) => {
        console.log(err)
      }
    })
  }

  toggleDarkMode() {
    if (this.darkMode) {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
  }

  logOut() {
    this.websocketService.disconnect();
    this.loginService.logout()
    this.navigateTo("../login")
  }

  loadUnreadNotification() {

  }


  //=======================================================================================================

  getUserRoleAndId() {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);
        this.userRole = user.role.toLowerCase()
        if (user.idUser) {
          this.userId = user.idUser
        }
      } catch (error) {
        console.error("Errore nel parsing dei dati dell'utente:", error);
      }
    } else {
      console.warn("Nessun utente trovato in sessionStorage.");
    }
  }

  getSeverity(status: string): any {
    if (status) {
      switch (status.toLocaleLowerCase()) {
        case 'aperto': return 'warn';
        case 'in_lavorazione': return 'info';
        case 'risolto': return 'success';
        case 'rifiutato': return 'danger';

        case 'superadmin': return 'danger';
        case 'admin': return 'help';
        case 'employee': return 'info';

        case 'attivo': return 'help';
        case 'guasto': return 'warn';
        case 'dismesso': return 'contrast';
        case 'in_manutenzione': return 'info';

        default: return 'success';
      }
    }
  }

}
