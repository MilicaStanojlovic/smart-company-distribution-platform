import { Injectable } from '@angular/core';
import {environment} from "../../env/environment";
import {HttpClient, HttpParams} from "@angular/common/http";
import {Observable} from "rxjs";
import {Product, ProductResponsePage} from "./product.model";

@Injectable({
    providedIn: 'root'
})
export class ProductService {

    private apiUrl = environment.apiHost + '/api/products';

    constructor(private http: HttpClient) { }


    getProducts(params: {
        page: number,
        size: number,
        search?: string,
        categories?: string[],
        factoryId?: number
    }): Observable<ProductResponsePage> {
        let httpParams = new HttpParams()
            .set('page', params.page)
            .set('size', params.size);

        if (params.search) {
            httpParams = httpParams.set('search', params.search);
        }

        if (params.categories && params.categories.length > 0) {
            httpParams = httpParams.set('categories', params.categories.join(','));
        }

        if (params.factoryId !== undefined && params.factoryId !== null) {
            httpParams = httpParams.set('factoryId', params.factoryId.toString());
        }

        return this.http.get<ProductResponsePage>(`${this.apiUrl}`, { params: httpParams });
    }


    create(formData: FormData): Observable<any> {
        return this.http.post(this.apiUrl, formData);
    }


    getById(id: number): Observable<Product> {
        return this.http.get<Product>(`${this.apiUrl}/${id}`);
    }


    update(id: number, formData: FormData): Observable<Product> {
        return this.http.put<Product>(`${this.apiUrl}/${id}`, formData);
    }


    delete(productId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${productId}`);
    }

    // Zahtev 5.6: Dobavljanje proizvoda sa sumom zaliha iz svih magacin 
    getProductsWithTotalStock(): Observable<any[]> {
        return this.http.get<any[]>(`${this.apiUrl}/with-stock`);
    }

    // Zahtev 5.6: Kreiranje porudžbine i iniciranje PDF fakture 
    createOrder(orderData: any): Observable<any> {
        // Šaljemo na /api/shop/orders prema logici prodavnice
        return this.http.post(`${environment.apiHost}/api/shop/orders`, orderData);
    }
    getAvailableProducts(page: number, size: number, search?: string): Observable<any> {
    let params = new HttpParams()
        .set('page', page.toString())
        .set('size', size.toString());

    if (search) {
        params = params.set('search', search);
    }

    return this.http.get<any>(`${this.apiUrl}/available`, { params });
}
}
