import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserResponse } from '../model/user/user-response.model';
import { User } from '../model/user/user.model';
import { PagedResponse } from '../model/response/paged-response.model';
import { AllUsers } from '../model/user/all-users.model';

@Injectable({
    providedIn: 'root'
})
export class UserService {
    private apiUrl = 'http://localhost:8080/users';

    constructor(private http: HttpClient) { }

    getUserById(userId: number): Observable<UserResponse> {
        return this.http.get<UserResponse>(`${this.apiUrl}/${userId}`);
    }

    getUsers(
        page: number,
        pageSize: number,
        filters?: any
    ): Observable<PagedResponse<User>> {
        let params = new HttpParams()
            .set('page', page.toString())
            .set('pageSize', pageSize.toString());

        if (filters) {
            Object.keys(filters).forEach(key => {
                console.log(key, filters[key])
                params = params.set(key, filters[key]);
            });
        }

        return this.http.get<PagedResponse<User>>(`${this.apiUrl}/search`, { params });
    }

    countUsers() {
        return this.http.get<number>(`${this.apiUrl}/count`)
    }

    getAllUsers() {
        return this.http.get<Array<AllUsers>>(`${this.apiUrl}/all`);
    }

    updateUser(user: any): Observable<UserResponse> {
        return this.http.patch<UserResponse>(`${this.apiUrl}/${user.id}`, user);
    }

    deleteUser(userId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${userId}`);
    }

    createUser(user: User): Observable<UserResponse> {
        return this.http.post<UserResponse>(`${this.apiUrl}`, user);
    }
}
