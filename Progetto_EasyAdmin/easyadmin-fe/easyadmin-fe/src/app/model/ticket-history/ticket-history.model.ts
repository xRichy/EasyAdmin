export interface TicketHistory {
    id: number;
    fkIdTicket: number;
    fkIdUser?: number;
    previousStatus?: string;
    newStatus?: string;
    changeCode: string;
    modifiedAt: string;
    note?: string;
}
