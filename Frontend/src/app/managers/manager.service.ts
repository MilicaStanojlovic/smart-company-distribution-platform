import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {environment} from "../../env/environment";

@Injectable({
    providedIn: 'root'
})
export class ManagerService {
    private apiUrl = environment.apiHost + "/api/managers";

    constructor(private http: HttpClient) {
    }

    search(query: string, page: number) {
        return this.http.get<any>(
            `${this.apiUrl}?q=${query}&page=${page}&size=20`
        );
    }


    block(managerId: number) {
        return this.http.put(`${this.apiUrl}/${managerId}/block`, {});
    }

    unblock(managerId: number) {
        return this.http.put(`${this.apiUrl}/${managerId}/unblock`, {});
    }

}