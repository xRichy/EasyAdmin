export interface Asset {
    id: number;
    name: string;
    type: string;
    brand: string;
    status: string;
    purchaseDate: string;
    failureDate?: string;
    userAssignmentDate?: string;
    fkIdUser?: number;

}