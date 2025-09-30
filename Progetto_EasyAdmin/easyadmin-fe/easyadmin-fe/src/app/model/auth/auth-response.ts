export interface AuthResponse {
    user: {
        idUser: string;
        email: string;
        role: string;
    };
    tokens: {
        accessToken: string;
        refreshToken: string;
    };
}