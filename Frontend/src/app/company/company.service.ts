import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';
import { Company } from './company.model';

@Injectable({
  providedIn: 'root'
})
export class CompanyService {

  private locationUrl = 'http://localhost:8087/api/locations';
  private apiUrl = `${environment.apiHost}/api/companies`; 

  constructor(private http: HttpClient) {}

  getLocations(): Observable<any[]> {
    return this.http.get<any[]>(this.locationUrl);
  }

  registerCompany(data: FormData): Observable<any> {
    return this.http.post(this.apiUrl, data);
  }

// company.service.ts

  getPendingCompanies(page: number = 0, size: number = 10): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/pending?page=${page}&size=${size}`);
  }

  getAllCompanies(page: number = 0, size: number = 10): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}?page=${page}&size=${size}`);
  }

  getCompanyById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  approveCompany(id: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}/approve`, {});
  }

  declineCompany(id: number, reason: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}/decline`, { reason: reason });
  }

  getMyCompanies(ownerId: number, page: number = 0, size: number = 10): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-companies/${ownerId}?page=${page}&size=${size}`);
  }
}