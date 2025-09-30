import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { PagedResponse } from "../model/response/paged-response.model";
import { CreateTicketHistory } from "../model/ticket-history/create-ticket-history.model";
import { TicketHistory } from "../model/ticket-history/ticket-history.model";
import { AddNoteTicketHistory } from "../model/ticket-history/add-note-ticket-history.model";
import { TicketHistoryChat } from "../model/ticket-history/ticket-history-chat.model";
import { CountStatesMonthResponse } from "../model/ticket-history/count-states-month-response.model";
import { TicketHistoryResponse } from "../model/ticket-history/ticket-history-response.model";


@Injectable({
    providedIn: 'root',
})
export class TicketHistoryService {
    private readonly API_URL = 'http://localhost:8080/ticket-history';

    constructor(private http: HttpClient) { }

    getTicketHistoryById(id: number): Observable<TicketHistory> {
        return this.http.get<TicketHistory>(`${this.API_URL}/${id}`);
    }

    listTicketHistory(page: number, pageSize: number): Observable<PagedResponse<TicketHistory>> {
        return this.http.get<PagedResponse<TicketHistory>>(`${this.API_URL}?page=${page}&pageSize=${pageSize}`);
    }

    searchTicketHistory(
        page: number,
        pageSize: number,
        fkIdTicket?: number,
        fkIdUser?: number,
        previousStatus?: string,
        newStatus?: string,
        changeCode?: string,
        modifiedAt?: string,
        note?: string
    ): Observable<PagedResponse<TicketHistory>> {
        let params = new HttpParams()
            .set('page', page.toString())
            .set('pageSize', pageSize.toString());

        if (fkIdTicket !== undefined) params = params.set('fkIdTicket', fkIdTicket.toString());
        if (fkIdUser !== undefined) params = params.set('fkIdUser', fkIdUser.toString());
        if (previousStatus) params = params.set('previousStatus', previousStatus);
        if (newStatus) params = params.set('newStatus', newStatus);
        if (changeCode) params = params.set('changeCode', changeCode);
        if (modifiedAt) params = params.set('modifiedAt', modifiedAt);
        if (note) params = params.set('note', note);

        return this.http.get<PagedResponse<TicketHistory>>(`${this.API_URL}/search`, { params });
    }

    getTicketHistoryWithEmails(idTicket: number) {
        return this.http.get<PagedResponse<TicketHistoryResponse>>(`${this.API_URL}/history-with-emails/${idTicket}`);
    }

    searchTicketHistoryByTicketId(
        fkIdTicket: number,
        page: number = 0,
        pageSize: number = 10000
    ): Observable<PagedResponse<TicketHistory>> {
        return this.searchTicketHistory(page, pageSize, fkIdTicket);
    }

    createTicketHistory(data: CreateTicketHistory): Observable<TicketHistory> {
        return this.http.post<TicketHistory>(this.API_URL, data);
    }

    deleteTicketHistoryById(id: number): Observable<void> {
        return this.http.delete<void>(`${this.API_URL}/${id}`);
    }

    addNoteToTicketHistory(idTicket: number, note: AddNoteTicketHistory): Observable<TicketHistory> {
        return this.http.post<TicketHistory>(`${this.API_URL}/${idTicket}/add-note`, note);
    }

    getChat(idTicket: number): Observable<TicketHistoryChat> {
        return this.http.get<TicketHistoryChat>(`${this.API_URL}/chat/${idTicket}`);
    }

    countStatesPerMonth(): Observable<CountStatesMonthResponse> {
        return this.http.get<CountStatesMonthResponse>(`${this.API_URL}/states`);
    }
}