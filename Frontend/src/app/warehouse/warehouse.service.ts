import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Warehouse, WarehousePage, WarehouseSector, TemperatureHistoryResponse } from './warehouse.model';
import { environment } from '../../env/environment';

@Injectable({
  providedIn: 'root'
})
export class WarehouseService {
  private baseUrl = `${environment.apiHost}/api/warehouses`; 

  constructor(private http: HttpClient) {}

  // LIST + PRETRAGA (paginacija)
  searchWarehouses(
    search = '',/*
    country?: string,
    city?: string,*/
    page = 0,
    size = 20
  ): Observable<WarehousePage> {
    let params = new HttpParams()
      .set('search', search)
      .set('page', page)
      .set('size', size);

    // if (country) params = params.set('country', country);
    // if (city) params = params.set('city', city);

    return this.http.get<WarehousePage>(this.baseUrl, { params });
  }

  // GET by id
  getWarehouse(id: number): Observable<Warehouse> {
    return this.http.get<Warehouse>(`${this.baseUrl}/${id}`);
  }


  getSectorTemperatureHistory(
    warehouseId: number,
    sectorId: number,
    period: string,
    from?: string,
    to?: string
  ): Observable<any[]> { // PROMENJENO sa TemperatureHistoryResponse na any[]

    let params = new HttpParams().set('period', period);
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);

    return this.http.get<any[]>(`http://localhost:8087/api/simulation/${warehouseId}/sectors/${sectorId}/temperature-history`, { params });
     
  }
  // CREATE
  createWarehouse(
    formValue: {
      name: string;
      address: string;
      locationId: number;
      sectors: WarehouseSector[];
    },
    images: File[]
  ): Observable<Warehouse> {
    const fd = this.toFormData(formValue, images);
    return this.http.post<Warehouse>(this.baseUrl, fd);
  }

  // UPDATE
  updateWarehouse(
    id: number,
    formValue: {
      name: string;
      address: string;
      locationId: number;
      sectors: WarehouseSector[];
    },
    images: File[]
  ): Observable<Warehouse> {
    const fd = this.toFormData(formValue, images);
    return this.http.put<Warehouse>(`${this.baseUrl}/${id}`, fd);
  }

  // DELETE
  deleteWarehouse(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  // pomoćna za FormData – mora da se poklopi sa WarehouseCreateUpdateDTO (name, address, locationId, sectorsJson, images)
  private toFormData(
    value: {
      name: string;
      address: string;
      locationId: number;
      sectors: WarehouseSector[];
    },
    images: File[]
  ): FormData {
    const fd = new FormData();
    fd.append('name', value.name);
    fd.append('address', value.address);
    fd.append('locationId', value.locationId.toString());
    fd.append('sectorsJson', JSON.stringify(value.sectors)); // backend parsira kao JSON string
    images.forEach(f => fd.append('images', f));
    return fd;
  }
  
}