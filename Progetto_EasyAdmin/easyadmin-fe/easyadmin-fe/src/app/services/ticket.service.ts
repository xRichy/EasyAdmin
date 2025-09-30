import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Ticket } from "../model/ticket/ticket.model";
import { PagedResponse } from "../model/response/paged-response.model";
import { TicketResponse } from "../model/ticket/ticket-response.model";
import { ChangeStatus } from "../model/ticket/change-status.model";

@Injectable({ providedIn: 'root' })
export class TicketService {

    private apiUrl = 'http://localhost:8080/tickets';

    constructor(private http: HttpClient) { }

    getTicketById(ticketId: number): Observable<TicketResponse> {
        return this.http.get<TicketResponse>(`${this.apiUrl}/${ticketId}`);
    }

    searchTickets(
        page: number,
        pageSize: number,
        filters?: any
    ): Observable<PagedResponse<TicketResponse>> {
        let params = new HttpParams()
            .set('page', page)
            .set('pageSize', pageSize);

        if (filters) {
            Object.keys(filters).forEach(key => {
                console.log(key, filters[key])
                params = params.set(key, filters[key]);
            });
        }

        return this.http.get<PagedResponse<TicketResponse>>(`${this.apiUrl}/search`, { params });
    }

    countActiveTickets(): Observable<number> {
        return this.http.get<number>(`${this.apiUrl}/active/count`);
    }

    createTicket(ticket: Ticket): Observable<Ticket> {
        return this.http.post<Ticket>(`${this.apiUrl}`, ticket);
    }

    updateTicket(ticket: Ticket): Observable<Ticket> {
        return this.http.patch<Ticket>(`${this.apiUrl}/${ticket.id}`, ticket);
    }

    deleteTicket(idTicket: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${idTicket}`);
    }

    changeStatus(idTicket: number, newStatus: string): Observable<Ticket> {
        if (newStatus !== "APERTO" && newStatus !== "IN_LAVORAZIONE" && newStatus !== "RIFIUTATO" && newStatus !== "RISOLTO") {
            throw new Error("Nuovo Stato non valido");
        }

        const changeStatusModel: ChangeStatus = {
            status: newStatus,
            modifiedByUserId: 0
        };

        return this.http.patch<Ticket>(`${this.apiUrl}/status/${idTicket}`, changeStatusModel);
    }


}