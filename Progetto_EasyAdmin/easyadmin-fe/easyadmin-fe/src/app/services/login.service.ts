import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { LoginUser } from "../model/auth/login-user.model";
import { BehaviorSubject, catchError, filter, Observable, switchMap, take, tap, throwError } from "rxjs";
import { AuthResponse } from "../model/auth/auth-response";
import { Router } from "@angular/router";
import { DTOTokens } from "../model/auth/tokens.model";


@Injectable({
    providedIn: 'root'
})
export class LoginService {
    private apiUrl = 'http://localhost:8080/auth/login'

    private isRefreshing = false;
    private refreshSubject = new BehaviorSubject<string | null>(null);


    constructor(private http: HttpClient, private router: Router) { }

    loginUser(login: LoginUser): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.apiUrl}`, login).pipe(
            tap(response => {

                const { accessToken, refreshToken } = response.tokens;
                const { idUser, email, role } = response.user;

                sessionStorage.setItem('accessTokenEasyAdmin', accessToken);
                sessionStorage.setItem('userEasyAdmin', JSON.stringify({ idUser, email, role }));

                sessionStorage.setItem('refreshTokenEasyAdmin', refreshToken);

            }),
            catchError(error => {

                console.error("Errore login: ", error);
                return throwError(() => new Error('Errore durante il login'));

            })
        );
    }

    logout(): void {
        sessionStorage.removeItem('accessTokenEasyAdmin');
        sessionStorage.removeItem('userEasyAdmin');
        sessionStorage.removeItem('refreshTokenEasyAdmin');
        sessionStorage.removeItem('User-Sidebar')
    }

    isAuthenticated(): boolean {
        return !!sessionStorage.getItem('accessTokenEasyAdmin')
    }

    getUserInfo() {
        const user = sessionStorage.getItem('userEasyAdmin');
        return user ? JSON.parse(user) : null;
    }


    getAccessToken(): string | null {
        return sessionStorage.getItem('accessTokenEasyAdmin');
    }

    getRefreshToken(): string | null {
        return sessionStorage.getItem('refreshTokenEasyAdmin');
    }

    refreshTokens() {

        const accessToken = this.getAccessToken();
        const refreshToken = this.getRefreshToken();

        if (!accessToken || !refreshToken) {
            return throwError(() => new Error('Token mancante'));
        }

        return this.http.post<DTOTokens>('http://localhost:8080/auth/login/refresh', {
            accessToken,
            refreshToken
        }, {
            headers: {
                Authorization: `Bearer ${accessToken}`
            }
        }).pipe(
            switchMap((newTokens: DTOTokens) => {
                this.saveTokens(newTokens);
                this.isRefreshing = false;
                this.refreshSubject.next(newTokens.accessToken);
                return this.refreshSubject.pipe(take(1));
            }),
            catchError(err => {
                this.isRefreshing = false;
                this.logout();
                return throwError(() => err);
            })
        );

    }

    saveTokens(tokens: DTOTokens): void {
        sessionStorage.setItem('accessTokenEasyAdmin', tokens.accessToken);
        sessionStorage.setItem('refreshTokenEasyAdmin', tokens.refreshToken);
    }


}