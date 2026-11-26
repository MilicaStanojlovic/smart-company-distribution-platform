import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AppLocation {
  id: number;
  country: string;
  city: string;
  latitude: number | null;
  longitude: number | null;
}
@Injectable({
  providedIn: 'root'
})
export class LocationService {

  private baseUrl = '/api/locations';
  private locationUrl = 'http://localhost:8087/api/locations';
  constructor(private http: HttpClient) {}

  getLocations(): Observable<AppLocation[]> {
    return this.http.get<AppLocation[]>(this.locationUrl); // baseUrl
  }
}
