export interface Ticket {
    id: number;
    name: string;
    description: string;
    status: string;
    openDate: string;
    closeDate?: string;
    fkIdUser: number;
    fkIdAsset: number;
}