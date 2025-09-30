import { HttpErrorResponse, HttpEvent, HttpHandler, HttpHandlerFn, HttpInterceptor, HttpRequest } from "@angular/common/http";
import { inject } from "@angular/core";
import { Router } from "@angular/router";
import { BehaviorSubject, catchError, filter, Observable, switchMap, take, throwError } from "rxjs";
import { LoginService } from "../services/login.service";

const isRefreshing$ = new BehaviorSubject<boolean>(false);
const newAccessToken$ = new BehaviorSubject<string | null>(null);

export function authInterceptor(req: HttpRequest<any>, next: HttpHandlerFn): Observable<HttpEvent<any>> {

    const loginService = inject(LoginService);
    const routerInj = inject(Router);

    const excludedUrls = [
        'http://localhost:8080/auth/login',
        'http://localhost:8080/auth/login/refresh'
    ];

    if (excludedUrls.some(url => req.url.startsWith(url))) {
        return next(req);
    }

    const token = loginService.getAccessToken();


    let authReq = req;
    if (token) {
        authReq = req.clone({
            setHeaders: {
                Authorization: `Bearer ${token}`
            }
        });
    }

    return next(authReq).pipe(
        catchError((error: HttpErrorResponse) => {
            if (error.status === 401 && loginService.getRefreshToken()) {
                if (isRefreshing$.value) {
                    return newAccessToken$.pipe(
                        filter(newToken => !!newToken),
                        take(1),
                        switchMap(newToken => {
                            const clonedReq = req.clone({
                                setHeaders: {
                                    Authorization: `Bearer ${newToken}`
                                }
                            });
                            return next(clonedReq);
                        })
                    );
                } else {
                    isRefreshing$.next(true);
                    newAccessToken$.next(null);

                    return loginService.refreshTokens().pipe(
                        switchMap(newAccessToken => {
                            newAccessToken$.next(newAccessToken);
                            isRefreshing$.next(false);
                            const clonedReq = req.clone({
                                setHeaders: {
                                    Authorization: `Bearer ${newAccessToken}`
                                }
                            });
                            return next(clonedReq);
                        }),
                        catchError(() => {
                            isRefreshing$.next(false);
                            loginService.logout();
                            routerInj.navigate(['/login']);
                            return throwError(() => new Error('Session expired'));
                        })

                    );
                }
            }

            return next(req);
        })
    );
}