import { HttpClient, HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { environment } from "../../env/environment";
import { Observable } from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class VehicleService {

  private apiUrl = `${environment.apiHost}/api/vehicles`; 

  constructor(private http: HttpClient) {}

  getMakes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/meta/makes`);
  }

  getModels(makeId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/meta/makes/${makeId}/models`);
  }

  getModelsByMake(makeId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/meta/makes/${makeId}/models`);
  }

  getVehicleById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  updateVehicle(id: number, data: FormData): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data);
  }

  searchVehicles(query: string, page: number = 0, size: number = 10): Observable<any> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (query) {
      params = params.set('query', query); 
    }
    
    return this.http.get<any>(this.apiUrl, { params });
  }

  createVehicle(data: FormData): Observable<any> {
    return this.http.post(`${this.apiUrl}`, data);
  }

  deleteVehicle(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getVehicleHistory(id: number, period: string, from?: string, to?: string): Observable<any[]> {
    let params = new HttpParams().set('period', period);
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);

    return this.http.get<any[]>(`http://localhost:8087/api/simulation/history/${id}`, { params });
  }

  getActiveVehicles(): Observable<any[]> {
    return this.http.get<any[]>(`http://localhost:8087/api/simulation/active`);
  }
}