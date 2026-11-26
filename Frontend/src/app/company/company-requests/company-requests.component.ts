import { Component, OnInit } from '@angular/core';
import { CompanyService } from '../company.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-company-requests',
  standalone: false,
  templateUrl: './company-requests.component.html',
  styleUrls: ['./company-requests.component.css']
})
export class CompanyRequestsComponent implements OnInit {

  activeTab: 'pending' | 'all' = 'pending';

  pendingCompanies: any[] = [];
  allCompanies: any[] = [];

  currentPage: number = 0;
  pageSize: number = 10;
  totalPages: number = 0;
  totalElements: number = 0;

  Math = Math;

  constructor(private companyService: CompanyService, private router: Router) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    if (this.activeTab === 'pending') {
      this.companyService.getPendingCompanies(this.currentPage, this.pageSize).subscribe(res => {
        this.pendingCompanies = res.content;
        this.totalPages = res.totalPages;
        this.totalElements = res.totalElements;
      });
    } else {
      this.companyService.getAllCompanies(this.currentPage, this.pageSize).subscribe(res => {
        this.allCompanies = res.content;
        this.totalPages = res.totalPages;
        this.totalElements = res.totalElements;
      });
    }
  }

  setActiveTab(tab: 'pending' | 'all') {
    this.activeTab = tab;
    this.currentPage = 0; 
    this.loadData();
  }

  onPageChange(newPage: number) {
    this.currentPage = newPage;
    this.loadData();
  }

  openDetails(id: number) {
    this.router.navigate(['/company-details', id]);
  }

  onPageSizeChange(event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    this.pageSize = Number(selectElement.value);
    
    this.currentPage = 0; 
    
    this.loadData();
  }
}