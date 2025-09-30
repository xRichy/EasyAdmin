export interface CreateTicketHistory {
    idTicket: number;
    idUser: number;
    previousStatus?: string;
    newStatus?: string;
    change: string;
    note?: string;
}