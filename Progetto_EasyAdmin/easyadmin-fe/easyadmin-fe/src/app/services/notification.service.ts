import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { NotificationResponse } from '../model/notification/notification-response.model';

@Injectable({
    providedIn: 'root'
})
export class NotificationService {
    private http = inject(HttpClient);
    private baseUrl = 'http://localhost:8080/notifications';

    constructor() { }

    /**
     * Recupera tutte le notifiche non lette per un dato utente.
     * @param idUser L'ID dell'utente.
     * @returns Un Observable che emette un array di NotificationResponseDTO.
     */
    getAllUnreadNotifications(idUser: number): Observable<NotificationResponse[]> {
        return this.http.get<NotificationResponse[]>(`${this.baseUrl}/unread/${idUser}`);
    }

    /**
     * Marca tutte le notifiche come lette per un dato utente.
     * @param idUser L'ID dell'utente.
     * @returns Un Observable che emette void (indica il successo dell'operazione).
     */
    markAllAsRead(idUser: number): Observable<void> {
        return this.http.put<void>(`${this.baseUrl}/read/${idUser}`, {});
    }

    /**
     * Marca una specifica notifica come letta.
     * @param id L'ID della notifica da marcare come letta.
     * @returns Un Observable che emette void (indica il successo dell'operazione).
     */
    markNotificationAsRead(id: number): Observable<void> {
        return this.http.patch<void>(`${this.baseUrl}/${id}/read`, {});
    }

    markAllOfTicket(id: number): Observable<void> {
        return this.http.patch<void>(`${this.baseUrl}/read-for-ticket/${id}`, {});
    }
}