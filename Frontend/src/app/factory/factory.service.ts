import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from "@angular/common/http";
import {Observable} from "rxjs";
import {Factory, FactoryOption, FactoryResponsePage} from "./factory.model";
import {environment} from "../../env/environment";

@Injectable({
    providedIn: 'root'
})
export class FactoryService {

    private apiUrl = environment.apiHost + '/api/factories';

    constructor(private http: HttpClient) { }


    searchFactories(term: string, limit = 10): Observable<FactoryOption[]> {
        const params = new HttpParams()
            .set('q', term)
            .set('limit', limit.toString());
        return this.http.get<FactoryOption[]>(`${this.apiUrl}/search`, { params });
    }


    create(data: FormData): Observable<any> {
        return this.http.post(this.apiUrl, data);
    }


    getById(id: number): Observable<Factory> {
        return this.http.get<Factory>(`${this.apiUrl}/${id}`);
    }


    getFactories(params: {page: number, size: number, search?: string}): Observable<FactoryResponsePage> {
        let httpParams = new HttpParams()
            .set('page', params.page)
            .set('size', params.size);

        if (params.search) {
            httpParams = httpParams.set('search', params.search);
        }

        return this.http.get<FactoryResponsePage>(`${this.apiUrl}`, { params: httpParams });
    }


    update(id: number, data: FormData): Observable<Factory> {
        return this.http.put<Factory>(`${this.apiUrl}/${id}`, data);
    }


    delete(factoryId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${factoryId}`);
    }


    getProductionStats(factoryId: number, productId: number, range: string, startDate: string, endDate: string): Observable<any> {
        return this.http.get(`${environment.apiHost}/api/simulation/factory/${factoryId}/production-stats`, {
            params: {
                productId: productId,
                range: range,
                startDate: startDate || '',
                endDate: endDate || ''
            }
        });
    }

}
