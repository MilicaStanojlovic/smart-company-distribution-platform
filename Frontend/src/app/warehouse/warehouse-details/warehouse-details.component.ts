import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Warehouse, TemperatureHistoryResponse } from '../warehouse.model';
import { WarehouseService } from '../warehouse.service';
import { Location } from '@angular/common';
import * as L from 'leaflet';
import { ChartConfiguration, ChartOptions } from 'chart.js';
import { interval, Subscription } from 'rxjs';

@Component({
  selector: 'app-warehouse-details',
  standalone: false,
  templateUrl: './warehouse-details.component.html',
  styleUrl: './warehouse-details.component.css'
})
export class WarehouseDetailsComponent implements OnInit,OnDestroy {
  warehouse?: Warehouse;
  map: any;
  imageUrls: string[] = [];
  private refreshSubscription?: Subscription;
  selectedSector?: any;

  selectedPeriod = '7D';
  customFrom = '';
  customTo = '';
  
// =======================
// CHART DEFINICIJA
// =======================

public temperatureChartData: ChartConfiguration<'line'>['data'] = {
  labels: [],
  datasets: [
    {
      data: [],
      label: 'Average Temperature (°C)',
      borderColor: '#001E50',
      backgroundColor: 'rgba(0,30,80,0.1)',
      tension: 0.4,
      fill: true
    }
  ]
};

public temperatureChartOptions: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: true
    }
  },
  scales: {
    y: {
      beginAtZero: false,
      title: {
        display: true,
        text: 'Temperature (°C)'
      }
    }
  }
};

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private warehouseService: WarehouseService,
    private location: Location
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.loadWarehouse(id);
      // Pokrećemo osvežavanje svakih 10 sekundi
      this.refreshSubscription = interval(10000).subscribe(() => {
        this.refreshData(id);
      });
    }
  }
  ngOnDestroy(): void {
    // Obavezno ugasi interval kada korisnik ode sa stranice
    this.refreshSubscription?.unsubscribe();
  }
  refreshData(id: number): void {
    this.warehouseService.getWarehouse(id).subscribe(w => {
      this.warehouse = w;
      // Ako je otvoren grafik, osveži i njega
      if (this.selectedSector && this.selectedPeriod !== 'CUSTOM') {
         this.loadTemperature(this.selectedPeriod);
      }
    });
  }
  loadWarehouse(id: number): void {
    this.warehouseService.getWarehouse(id).subscribe(w => {
      this.warehouse = w;
      
      this.warehouse.sectors.forEach((sector: any) => {
        console.log("Naziv sektora:", sector.name);
        console.log("Poslednja temperatura:", sector.lastTemperature);
        
      });

      this.imageUrls = w.pictureUrls || [];
      
      if (w.sectors && w.sectors.length > 0) {
        this.selectedSector = w.sectors[0];
        this.loadTemperature('7D');
      }

      setTimeout(() => {
      this.initMap();
    }, 300);
  });
  }

  initMap(): void {
    if (this.map) {
      this.map.remove();
    }
    if (!this.warehouse || (!this.warehouse.latitude && !this.warehouse.longitude)) return;

    this.map = L.map('warehouseDetailMap').setView(
      [this.warehouse.latitude!, this.warehouse.longitude!],
      10
    );

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    L.marker([this.warehouse.latitude!, this.warehouse.longitude!])
      .addTo(this.map)
      .bindPopup(`<b>${this.warehouse.name}</b><br>${this.warehouse.city}, ${this.warehouse.country}`);
  }

  goBack(): void {
    this.location.back();
  }

  editWarehouse(): void {
    if (!this.warehouse?.id) return;
    this.router.navigate(['/warehouse-form', this.warehouse.id]);
  }

  deleteWarehouse(): void {
    if (!this.warehouse?.id) return;

    const ok = confirm('Are you sure you want to permanently delete this warehouse?');
    if (!ok) return;

    this.warehouseService.deleteWarehouse(this.warehouse.id).subscribe({
      next: () => {
        alert('Warehouse deleted.');
        this.router.navigate(['/warehouses']);
      },
      error: (err) => {
        console.error(err);
        alert('Error deleting warehouse.');
      }
    });
  }
  selectSector(sector: any): void {
    this.selectedSector = sector;
    //this.loadTemperature(this.selectedPeriod);
    this.loadTemperature('7D');
  }
  loadTemperature(period: string) {
  if (!this.selectedSector || !this.warehouse) return;

  this.selectedPeriod = period;
  let fromIso: string | undefined;
  let toIso: string | undefined;

  if (period === 'CUSTOM') {
    if (!this.customFrom || !this.customTo) {
      alert('Molimo izaberite oba datuma.');
      return;
    }
    
    const fromDate = new Date(this.customFrom);
    const toDate = new Date(this.customTo);

    const diff = toDate.getTime() - fromDate.getTime();
    const oneYear = 365 * 24 * 60 * 60 * 1000;

    if (fromDate > toDate) {
      alert('From date must be before To date.');
      return;
    }
    if (diff < 0) {
      alert('Datum "Od" mora biti pre datuma "Do".');
      return;
    }
    if (diff > oneYear) {
      alert('Range cannot exceed one year.');
      return;
    }
    fromDate.setHours(0,0,0,0);
    toDate.setHours(23,59,59,999);

    fromIso = fromDate.toISOString();
    toIso = toDate.toISOString();
  }

  this.warehouseService.getSectorTemperatureHistory(
    this.warehouse.id, 
    this.selectedSector.id, 
    this.selectedPeriod, 
    fromIso, 
    toIso
  ).subscribe({
    next: (data) => {
      // Mapiramo labelu tako da bude čitljiva (npr. DD.MM.YYYY)
      const labels = data.map(d => new Date(d.label).toLocaleDateString('sr-RS'));
      const values = data.map(d => d.value);

      // Ažuriramo Chart objekat
      this.temperatureChartData = {
        labels: labels,
        datasets: [{
          data: values,
          label: `Prosečna temperatura - ${this.selectedSector.name} (°C)`,
          borderColor: '#00B0F0', // Svetlija plava za temperaturu
          backgroundColor: 'rgba(0,176,240,0.1)',
          fill: true,
          tension: 0.4
        }]
      };
    }
  });
}
  loadTemperature22(period: string) {
  if (!this.selectedSector || !this.warehouse) return;

  this.selectedPeriod = period;
  let fromIso: string | undefined;
  let toIso: string | undefined;

  if (period === 'CUSTOM' && this.customFrom && this.customTo) {
    const fromDate = new Date(this.customFrom);
    const toDate = new Date(this.customTo);
    
    const diff = toDate.getTime() - fromDate.getTime();
    const oneYear = 365 * 24 * 60 * 60 * 1000;

    if (diff > oneYear) {
      alert('Razlika između datuma ne sme biti veća od godinu dana.');
      return;
    }
    fromIso = fromDate.toISOString();
    toIso = toDate.toISOString();
  }

  this.warehouseService.getSectorTemperatureHistory(
    this.warehouse.id, 
    this.selectedSector.id, 
    period, 
    fromIso, 
    toIso
  ).subscribe({
    next: (data: any[]) => { // Podaci stižu kao niz TemperatureGraphDataDTO
      const labels = data.map(d => d.label); // Izvlačimo datume
      const values = data.map(d => d.value); // Izvlačimo temperature

      this.temperatureChartData = {
        labels: labels,
        datasets: [{
          data: values,
          label: `Average Temperature (°C)`,
          borderColor: '#001E50',
          backgroundColor: 'rgba(0,30,80,0.1)',
          fill: true,
          tension: 0.4
        }]
      };
    },
    error: (err) => console.error("Greška na backendu:", err)
  });
}
}
