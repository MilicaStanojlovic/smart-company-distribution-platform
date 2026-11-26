import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { VehicleService } from '../vehicle.service';
import * as L from 'leaflet';
import { ChartConfiguration, ChartOptions } from 'chart.js';

@Component({
  selector: 'app-vehicle-details',
  standalone: false,
  templateUrl: './vehicle-details.component.html',
  styleUrl: './vehicle-details.component.css'
})
export class VehicleDetailsComponent implements OnInit {

  vehicle: any = null;
  
  imageUrls: string[] = [];
  currentImageIndex: number = 0;

  currentPage: number = 0;
  pageSize: number = 10;
  totalElements: number = 0;
  totalPages: number = 0;

  map: any;
  
  public lineChartData: ChartConfiguration<'line'>['data'] = {
    labels: [],
    datasets: [{
      data: [],
      label: 'Distance (km)',
      borderColor: '#001E50', // VW Tamno plava
      backgroundColor: 'rgba(0, 30, 80, 0.2)', // Providna plava za "Area" efekat
      fill: true, // Ovo ga pretvara u Area Chart
      tension: 0.4, // Zaobljuje liniju da izgleda "prirodnije"
      pointRadius: 3,
      pointHoverRadius: 6
    }]
  };

  public lineChartOptions: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false },
      tooltip: {
        mode: 'index',
        intersect: false
      }
    },
    scales: {
      x: {
        grid: { display: false },
        ticks: { maxRotation: 45, minRotation: 45 }
      },
      y: {
        beginAtZero: true,
        title: { display: true, text: 'Distance (km)' }
      }
    }
  };

  selectedPeriod: string = '1W';
  customFrom: string = '';
  customTo: string = '';

  constructor(
    private route: ActivatedRoute, 
    private vehicleService: VehicleService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadVehicle(Number(id));
    }
  }

  loadVehicle(id: number) {
    this.vehicleService.getVehicleById(id).subscribe(data => {
      this.vehicle = data;

      console.log(data)
      if (this.vehicle.pictures && this.vehicle.pictures.length > 0) {
        this.imageUrls = this.vehicle.pictures;
      }

      setTimeout(() => {
        if (this.vehicle.currentLatitude && this.vehicle.currentLongitude) {
          this.initMap(this.vehicle.currentLatitude, this.vehicle.currentLongitude);
        } else {
            console.error("No coordinates!");
        }
      }, 100);

      this.loadHistory('1W');
    });
  }

  initMap(lat: number, lon: number) {
    if (this.map) this.map.remove(); 

    this.map = L.map('detailMap').setView([lat, lon], 13);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(this.map);

    const customIcon = L.divIcon({
      className: 'custom-pin',
      html: `
        <div class="pin-inner">
          <i class="fas fa-car"></i>
          <span class="pin-status ${this.vehicle.isOnline ? 'online' : 'offline'}"></span>
        </div>
      `,
      iconSize: [40, 40],
      iconAnchor: [20, 40],
      popupAnchor: [0, -45]
    });

    L.marker([lat, lon], { icon: customIcon }).addTo(this.map)
      .bindPopup(`<b>${this.vehicle.licensePlate}</b><br>Last Location`).openPopup();
  }

  loadHistory(period: string) {
    this.selectedPeriod = period;
    let fromIso = this.customFrom ? new Date(this.customFrom).toISOString() : undefined;
    let toIso = this.customTo ? new Date(this.customTo).toISOString() : undefined;

    this.vehicleService.getVehicleHistory(this.vehicle.id, period, fromIso, toIso).subscribe(data => {
      // Dinamičko formatiranje labela prema specifikaciji
      const labels = data.map(d => {
        const date = new Date(d.label);
        if (period === '1Y' || period === '6M') {
          return date.toLocaleDateString('sr-RS', { month: 'short', year: '2-digit' });
        }
        return date.toLocaleDateString('sr-RS', { day: '2-digit', month: 'short' });
      });

      const values = data.map(d => Math.round(d.value * 100) / 100);

      this.lineChartData = {
        labels: labels,
        datasets: [{
          ...this.lineChartData.datasets[0],
          data: values
        }]
      };
    });
  }

  prevImage(): void {
    if (this.imageUrls.length > 0) {
      this.currentImageIndex = (this.currentImageIndex - 1 + this.imageUrls.length) % this.imageUrls.length;
    }
  }

  nextImage(): void {
    if (this.imageUrls.length > 0) {
      this.currentImageIndex = (this.currentImageIndex + 1) % this.imageUrls.length;
    }
  }
}