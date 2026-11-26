import { Component, OnInit } from '@angular/core';
import { CompanyService } from '../company.service';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { Company } from '../company.model';

@Component({
  selector: 'app-my-companies',
  templateUrl: './my-companies.component.html',
  standalone: false,
  styleUrls: ['./my-companies.component.css']
})
export class MyCompaniesComponent implements OnInit {

  companies: Company[] = [];
  ownerId: number = 1;

  currentPage: number = 0;
  pageSize: number = 10;
  totalPages: number = 0;
  totalElements: number = 0;

  Math = Math;

  constructor(
    private companyService: CompanyService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      if (user && user.id) {
        this.ownerId = user.id;
        this.loadCompanies();
      } else {
        console.warn("User je null ili nema ID!");
      }
    });
  }

  loadCompanies() {
    this.companyService.getMyCompanies(this.ownerId, this.currentPage, this.pageSize).subscribe({
      next: (data) => {
        this.companies = data.content;
        this.totalPages = data.totalPages;
        this.totalElements = data.totalElements;

        this.companies.forEach(c => {
          if (c.pictures && c.pictures.length > 0) {
             const firstPic = c.pictures[0]; 
             c.thumbnail = firstPic; 
          }
        });
      },
      error: (err) => {
        console.error("Greška pri učitavanju firmi", err);
      }
    });
  }

  onPageChange(newPage: number) {
    if (newPage >= 0 && newPage < this.totalPages) {
      this.currentPage = newPage;
      this.loadCompanies();
    }
  }

  openDetails(id: number) {
     this.router.navigate(['/company-details', id]);
  }

  onPageSizeChange(event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    this.pageSize = Number(selectElement.value);
    
    this.currentPage = 0; 
    
    this.loadCompanies();
  }
}