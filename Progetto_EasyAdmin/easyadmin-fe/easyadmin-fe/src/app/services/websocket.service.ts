import { inject, Injectable } from '@angular/core';

import * as Stomp from 'stompjs';
import SockJS from 'sockjs-client';
import { Observable, Subject } from 'rxjs';
import { LoginService } from './login.service';
import { TicketHistory } from '../model/ticket-history/ticket-history.model';

@Injectable({
    providedIn: 'root'
})
export class WebsocketService {
    private readonly API_URL_BASE = 'http://localhost:8080';
    private stompClient: any;
    private messageSubject = new Subject<TicketHistory>();
    public newMessages$: Observable<TicketHistory> = this.messageSubject.asObservable();

    public notificationSubject = new Subject<any>();
    public newNotifications$: Observable<any> = this.notificationSubject.asObservable();

    private isConnected = false;
    private currentSubscription: any = null;
    private currentTicketId: number | null = null;

    private loginService = inject(LoginService);

    private socket: any;
    private ticketSubscriptions: { [ticketId: number]: any } = {};
    private connectionPromise: Promise<void> | null = null;

    private connectIfNeeded(): Promise<void> {
        if (this.isConnected && this.connectionPromise) {
            return this.connectionPromise;
        }

        this.connectionPromise = new Promise((resolve, reject) => {
            this.socket = new SockJS(`${this.API_URL_BASE}/ws`);
            this.stompClient = Stomp.over(this.socket);
            this.stompClient.debug = () => { };

            const token = this.loginService.getAccessToken();
            const connectHeaders: { [header: string]: string } = token
                ? { Authorization: `Bearer ${token}` }
                : {};

            this.stompClient.connect(connectHeaders, (frame: any) => {
                console.log('WebSocket connesso:', frame);
                this.isConnected = true;
                resolve();

            }, (error: any) => {
                console.error('Errore connessione WebSocket:', error);
                this.isConnected = false;
                this.connectionPromise = null;
                reject(error);
            });
        });

        return this.connectionPromise;
    }


    connect(ticketId: number): void {
        this.connectIfNeeded().then(() => {
            if (this.currentTicketId === ticketId && this.currentSubscription) return;

            if (this.currentSubscription) {
                this.currentSubscription.unsubscribe();
            }

            const topic = `/topic/ticket/${ticketId}`;
            console.log(`Sottoscrizione a: ${topic}`);

            this.currentSubscription = this.stompClient.subscribe(topic, (message: any) => {
                try {
                    const receivedMessage: TicketHistory = JSON.parse(message.body);
                    this.messageSubject.next(receivedMessage);
                } catch (e) {
                    console.error("Errore parsing messaggio chat:", e, message.body);
                }
            });

            this.currentTicketId = ticketId;
        }).catch(error => {
            console.error("Errore durante la connessione prima di connettere il ticket:", error);
        });
    }

    subscribeToNotifications(userId: number): void {
        this.connectIfNeeded().then(() => {
            const topic = `/topic/notifications/${userId}`;
            console.log(`Sottoscrizione notifiche a: ${topic}`);

            this.stompClient.subscribe(topic, (message: any) => {
                try {

                    const notification = JSON.parse(message.body);

                    console.log('Nuova Notifica ricevuta via WS:', notification);

                    this.notificationSubject.next(notification);
                } catch (e) {
                    console.error("Errore parsing notifica:", e, message.body);
                }
            });
        }).catch(error => {
            console.error("Errore durante la connessione prima di sottoscrivere alle notifiche:", error);
        });
    }

    subscribeToTicket(ticketId: number): void {
        this.connectIfNeeded().then(() => {
            if (this.ticketSubscriptions[ticketId]) return;

            const topic = `/topic/ticket/${ticketId}`;
            const sub = this.stompClient.subscribe(topic, (message: any) => {
                try {
                    const receivedMessage: TicketHistory = JSON.parse(message.body);
                    this.messageSubject.next(receivedMessage);
                } catch (e) {
                    console.error("Errore parsing messaggio:", e, message.body);
                }
            });

            this.ticketSubscriptions[ticketId] = sub;
        }).catch(error => {
            console.error("Errore durante la connessione prima di sottoscrivere al ticket:", error);
        });
    }



    disconnect(): void {
        if (this.stompClient !== null && this.isConnected) {
            if (this.currentSubscription) {
                console.log("Annullamento sottoscrizione WebSocket.");
                this.currentSubscription.unsubscribe();
                this.currentSubscription = null;
            }
            console.log("Disconnessione WebSocket.");
            try {
                this.stompClient.disconnect(() => {
                    console.log('WebSocket Disconnesso.');
                    this.isConnected = false;
                    this.currentTicketId = null;
                });
            } catch (e) {
                console.error("Errore durante la disconnessione STOMP:", e);
                this.isConnected = false;
                this.currentTicketId = null;
                this.currentSubscription = null;
            }
        }
    }

    disconnectTicketChannel(ticketId: number): void {
        const sub = this.ticketSubscriptions[ticketId];
        if (sub) {
            sub.unsubscribe();
            delete this.ticketSubscriptions[ticketId];
            console.log(`Disiscritto dal topic ticket ${ticketId}`);
        }
    }

}