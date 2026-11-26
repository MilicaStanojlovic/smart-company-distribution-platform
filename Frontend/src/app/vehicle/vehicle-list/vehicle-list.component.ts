import { Component, OnInit } from '@angular/core';
import { VehicleService } from '../vehicle.service';

@Component({
  selector: 'app-vehicle-list',
  standalone: false,
  templateUrl: './vehicle-list.component.html',
  styleUrl: './vehicle-list.component.css'
})
export class VehicleListComponent implements OnInit {

  public Math = Math;
  vehicles: any[] = [];
  searchQuery: string = '';

  currentPage: number = 0;
  pageSize: number = 10;
  totalElements: number = 0;
  totalPages: number = 0;

  constructor(private vehicleService: VehicleService) {}

  ngOnInit(): void {
    this.loadVehicles();
  }

  loadVehicles(page: number = 0) {
    this.currentPage = page;
    this.vehicleService.searchVehicles(this.searchQuery, this.currentPage, this.pageSize).subscribe({
      next: (data) => {
        this.vehicles = data.content; 
        this.totalElements = data.totalElements;
        this.totalPages = data.totalPages;
      },
      error: (err) => console.error('Error loading vehicles', err)
    });
  }

  onSearch() {
    this.loadVehicles(0);
  }

  onPageChange(page: number) {
    if (page >= 0 && page < this.totalPages) {
      this.loadVehicles(page);
    }
  }

  clearSearch() {
    this.searchQuery = '';
    this.loadVehicles();
  }

  onPageSizeChange(event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    this.pageSize = Number(selectElement.value);
    
    this.loadVehicles(0); 
  }

  deleteVehicle(id: number) {
    if (confirm('Are you sure you want to delete this vehicle? This action cannot be undone.')) {
      this.vehicleService.deleteVehicle(id).subscribe({
        next: () => {
          this.loadVehicles(); 
        },
        error: (err) => alert('Error deleting vehicle.')
      });
    }
  }

  getThumbnail(vehicle: any): string {
    if (!vehicle.imagePath) {
      return 'assets/images/car-placeholder.png'; 
    }

    let firstImageName = vehicle.imagePath;
    
    if (vehicle.imagePath.includes(';')) {
      firstImageName = vehicle.imagePath.split(';')[0];
    }

    return `http://localhost:8087/uploads/${firstImageName}`;
  }
}