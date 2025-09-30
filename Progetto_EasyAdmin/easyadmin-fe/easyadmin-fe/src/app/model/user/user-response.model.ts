export interface UserResponse {
    user: {
        id: string;
        name: string;
        surname: string;
        email: string;
        phone: string;
        imageUrl: string;
        role: string;
    };
}
