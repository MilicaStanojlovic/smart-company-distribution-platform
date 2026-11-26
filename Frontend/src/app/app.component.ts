import { Component } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router'; 
import { AuthService } from './auth/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  standalone: false,
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Frontend';
  showSidebar: boolean = false; 

  constructor(private router: Router, private auth: AuthService) {
    
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        const currentUrl = event.urlAfterRedirects;
        const loggedIn = this.auth.isLoggedIn();

        const noSidebarRoutes = ['/login', '/register', '/welcome'];
        const isNoSidebarPage = noSidebarRoutes.includes(currentUrl);

        this.showSidebar = loggedIn && !isNoSidebarPage;
      }
    });
  }
}