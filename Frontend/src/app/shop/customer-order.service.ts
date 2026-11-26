import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';

export interface OrderListDTO {
  id: number;
  orderDate: string;
  totalAmount: number;
  companyName: string;
  totalItems: number;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class CustomerOrdersService {

  //private baseUrl = '/api/orders';
  private baseUrl = `${environment.apiHost}/api/orders`; 

  constructor(private http: HttpClient) {}


  // ============================
  // LISTA PORUDŽBINA KUPCA
  // ============================

  // getOrders(
  //   search: string,
  //   page: number,
  //   size: number
  // ): Observable<PageResponse<OrderListDTO>> {

  //   let params = new HttpParams()
  //     .set('search', search)
  //     .set('page', page)
  //     .set('size', size);
    
  //   return this.http.get<PageResponse<OrderListDTO>>(
  //     `${this.baseUrl}/customer`,
  //     { params }
  //   );
  // }
  getOrders(customerId:number, search:string, page:number, size:number){

  return this.http.get<any>(
    `http://localhost:8087/api/orders/customer/${customerId}`,
    {
      params:{
        search:search,
        page:page,
        size:size
      }
    }
  );

}


}