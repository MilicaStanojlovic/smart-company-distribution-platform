import { Component, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-nav-bar-top',
  standalone: false,
  templateUrl: './nav-bar-top.component.html',
  styleUrl: './nav-bar-top.component.css'
})
export class NavBarTopComponent {
  dropdownOpen = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  toggleDropdown(): void {
    this.dropdownOpen = !this.dropdownOpen;
  }

  logout(): void {
    this.dropdownOpen = false;
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  // Klik bilo gde van dropdown-a -> zatvori dropdown
  @HostListener('document:click')
  closeDropdown(): void {
    this.dropdownOpen = false;
  }
}
