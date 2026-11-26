import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap, catchError, of } from 'rxjs';
import { JwtHelperService } from '@auth0/angular-jwt';
import { AppUser, AuthResponse, LoginRequest } from './model';
import { environment } from '../../env/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private apiUrlAuth = environment.apiHost + '/api/auth';
  private apiUrlUsers = environment.apiHost + '/api/users';

  private jwtHelper = new JwtHelperService();
  private tokenKey = 'currentAppUser';

  private role$ = new BehaviorSubject<string | null>(null);
  private user$ = new BehaviorSubject<AppUser | null>(null);

  constructor(private http: HttpClient) {
    const token = localStorage.getItem(this.tokenKey);
    if (token && !this.jwtHelper.isTokenExpired(token)) {
      this.updateRoleFromToken(token);
    } else {
      this.logout();
    }
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrlAuth}/login`, data).pipe(
      tap(res => {
        localStorage.setItem(this.tokenKey, res.jwt);

        this.updateRoleFromToken(res.jwt);

        this.fetchCurrentUser().subscribe({
            error: err => console.error('Greška pri dohvatanju usera nakon logina', err)
        });
      })
    );
  }

  fetchCurrentUser(): Observable<AppUser> {
    return this.http.get<AppUser>(`${this.apiUrlUsers}/current`).pipe(
      tap(user => {
        this.user$.next(user);
      }),
      catchError(err => {
        console.error("Neuspešno dohvatanje korisnika:", err);
        return of(null as any);
      })
    );
  }

  register(data: FormData): Observable<void> {
    return this.http.post<void>(`${this.apiUrlAuth}/register`, data);
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    this.role$.next(null);
    this.user$.next(null);
  }

  isLoggedIn(): boolean {
    const token = localStorage.getItem(this.tokenKey);
    return !!token && !this.jwtHelper.isTokenExpired(token);
  }

  get currentUser$(): Observable<AppUser | null> {
    return this.user$.asObservable();
  }

  get userRole$(): Observable<string | null> {
    return this.role$.asObservable();
  }

  getRole(): string | null {
    const token = localStorage.getItem(this.tokenKey);
    if (token) {
        return this.extractRole(token);
    }
    return null;
  }

  private updateRoleFromToken(token: string) {
    const role = this.extractRole(token);
    this.role$.next(role);
  }

  private extractRole(token: string): string | null {
    try {
      const decoded = this.jwtHelper.decodeToken(token);
      if (decoded?.role) {
        return Array.isArray(decoded.role) ? decoded.role[0] : decoded.role;
      }
    } catch (e) {
      console.error('Greška pri dekodiranju role:', e);
    }
    return null;
  }


  changePassword(newPassword: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrlAuth}/change-password`, { password: newPassword });
  }


  registerManager(formData: FormData): Observable<void> {
    return this.http.post<void>(`${this.apiUrlAuth}/register-manager`, formData);
  }

}