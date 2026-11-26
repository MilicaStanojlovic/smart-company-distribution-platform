import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Warehouse, WarehousePage } from '../warehouse.model';
import { WarehouseService } from '../warehouse.service';
import { AuthService } from '../../auth/auth.service';
import { Route } from '@angular/router';
@Component({
  selector: 'app-warehouse-list',
  standalone: false,
  templateUrl: './warehouse-list.component.html',
  styleUrl: './warehouse-list.component.css'
})
export class WarehouseListComponent implements OnInit {

  warehouses: Warehouse[] = [];
  pageData?: WarehousePage;

  search = '';
  country = '';
  city = '';
  page = 0;
  size = 10; //20

  // ivana
  currentPage: number = 0;
  pageSize: number = 10;
  totalElements: number = 0;
  totalPages: number = 0;

  constructor(
    private warehouseService: WarehouseService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // ako ti treba uloga, imaš authService, ali za listu magacina uglavnom nije obavezno
    this.loadWarehouses();
  }

  loadWarehouses(): void {
    this.warehouseService
      .searchWarehouses(this.search,/* this.country, this.city,*/ this.page, this.size)
      .subscribe(data => {
        this.pageData = data;
        this.warehouses = data.content;
        console.log(this.warehouses)
        // eventualni thumbnail: prva slika
        this.warehouses.forEach(w => {
          if (w.pictureUrls && w.pictureUrls.length > 0) {
            w.thumbnail = w.pictureUrls[0];   // bez (w as any)
          }
        });
        // this.warehouses.forEach(w => {
        //   if (w.pictureUrls && w.pictureUrls.length > 0) {
        //     (w as any).thumbnail = w.pictureUrls[0];
        //   }
        // });
      });
  }

  onSearchChange(): void {
    this.currentPage = 0;
    this.loadWarehouses();
  }

  nextPage(): void {
    if (this.pageData && this.page < this.pageData.totalPages - 1) {
      this.page++;
      this.loadWarehouses();
    }
  }

  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadWarehouses();
    }
  }

  openDetails(id: number): void {
    this.router.navigate(['/warehouses', id]);
  }
  deleteWarehouse(id: number) {
    if (confirm('Are you sure you want to delete this vehicle? This action cannot be undone.')) {
      this.warehouseService.deleteWarehouse(id).subscribe({
        next: () => {
          this.loadWarehouses(); 
        },
        error: (err) => alert('Error deleting vehicle.')
      });
    }
  }
  createNew(): void {
    this.router.navigate(['warehouse-form']);  
  }
  onPageSizeChange(event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    this.pageSize = Number(selectElement.value);
    
    this.loadWarehouses(); 
  }
}
