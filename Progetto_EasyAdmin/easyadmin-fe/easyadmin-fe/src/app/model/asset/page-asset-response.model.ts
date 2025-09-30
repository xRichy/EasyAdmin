export interface User {
    id: number;
    name: string;
    surname: string;
    email: string;
    phone: string;
    imageUrl: string;
    role: string;
}

export interface Asset {
    id: number;
    name: string;
    type: string;
    brand: string;
    status: string;
    purchaseDate: string;
    failureDate?: string | null;
    userAssignmentDate?: string | null;
    fkIdUser: number;
}

export interface AssetWithUser {
    user: User;
    asset: Asset;
}

export interface PageInfo {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
}

export interface PagedAssetResponse {
    content: AssetWithUser[];
    page: PageInfo;
}
