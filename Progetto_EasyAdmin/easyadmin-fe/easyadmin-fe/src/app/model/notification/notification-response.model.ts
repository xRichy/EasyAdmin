export interface NotificationResponse {
    id: number;
    ticketId: number;
    userId: number;
    ticketHistoryId: number;
    timestampCreate: string;

    read: boolean;
    ticketName: string;
    ticketDescription: string;
    changeCode: string;
    note: string;
}