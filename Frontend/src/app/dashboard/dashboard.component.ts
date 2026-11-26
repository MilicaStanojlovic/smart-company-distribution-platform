import { Component, OnDestroy, OnInit } from '@angular/core';
import * as L from 'leaflet'; // Promenjeno u * as L da bi se izbegli problemi sa importom
import { Subscription, interval } from 'rxjs';
import { VehicleService } from '../vehicle/vehicle.service';
import { ChartConfiguration, ChartOptions } from 'chart.js';
import {AbstractControl, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators} from "@angular/forms";
import {AuthService} from "../auth/auth.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {Router} from "@angular/router";


export const passwordMatchValidator: ValidatorFn = (
    control: AbstractControl
): ValidationErrors | null => {

  const newPassword = control.get('newPassword')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  if (!newPassword || !confirmPassword) {
    return null;
  }

  return newPassword === confirmPassword
      ? null
      : { passwordMismatch: true };
};



@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit, OnDestroy {

map: any;
  vehicles: any[] = [];
  markers: any = {};
  refreshSubscription: Subscription | undefined;

  showPasswordModal: boolean = false;
  passwordForm = new FormGroup({
    newPassword: new FormControl('', [Validators.required, Validators.minLength(8)]),
    confirmPassword: new FormControl('', [Validators.required])
  },
  {validators: passwordMatchValidator }
  );

  isPasswordVisible = false;
  passwordFieldType: 'password' | 'text' = 'password';

  constructor(private router: Router,
              private snackBar: MatSnackBar,
              private authService: AuthService,
              private vehicleService: VehicleService) {}

  ngOnInit(): void {
    this.initMap();
    this.loadVehicles();
    this.refreshSubscription = interval(10000).subscribe(() => this.loadVehicles());

    this.authService.currentUser$.subscribe(user => {
      if (user && !user.passwordChanged) {
        this.showPasswordModal = true;
      }
    })

  }

  ngOnDestroy(): void {
    if (this.refreshSubscription) this.refreshSubscription.unsubscribe();
  }

  // -----------------------------------------------------------------------
  // 1. KONFIGURACIJA ZA FACTORY CHART (Line Chart) - HARDCODED
  // -----------------------------------------------------------------------
  public factoryChartData: ChartConfiguration<'line'>['data'] = {
    labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
    datasets: [
      {
        data: [1000, 5000, 4000, 8000, 9000, 11000],
        label: 'Production A',
        fill: true,
        tension: 0.4, // Zaobljene linije kao na slici
        borderColor: '#001E50', // VW Tamno plava
        backgroundColor: 'rgba(0, 30, 80, 0.1)'
      },
      {
        data: [2000, 3000, 5500, 7000, 6000, 5500],
        label: 'Production B',
        fill: true,
        tension: 0.4,
        borderColor: '#00B0F0', // VW Svetlo plava
        backgroundColor: 'rgba(0, 176, 240, 0.1)'
      }
    ]
  };

  public factoryChartOptions: ChartOptions<'line'> = {
    responsive: true,
    plugins: { legend: { display: false } } // Sakrij legendu za čistiji izgled
  };

  // -----------------------------------------------------------------------
  // 2. KONFIGURACIJA ZA WAREHOUSE CHART (Bar Chart) - HARDCODED
  // -----------------------------------------------------------------------
  public warehouseChartData: ChartConfiguration<'bar'>['data'] = {
    labels: ['Sector 1', 'Sector 2', 'Sector 3', 'Sector 4', 'Sector 5', 'Sector 6'],
    datasets: [
      {
        data: [28, 22, 18, 24, 15, 8],
        label: 'Occupancy',
        // Bojimo stubiće ručno: Zeleno za OK, Crveno za puno/offline
        backgroundColor: [
          '#28a745', '#28a745', '#28a745', // Prva 3 zelena
          '#dc3545', '#dc3545', '#dc3545'  // Poslednja 3 crvena
        ],
        borderRadius: 4
      }
    ]
  };

  public warehouseChartOptions: ChartOptions<'bar'> = {
    responsive: true,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true } }
  };

  // -----------------------------------------------------------------------
  // 3. KONFIGURACIJA ZA VEHICLE MAP
  // -----------------------------------------------------------------------
  initMap() {
    this.map = L.map('dashboardMap').setView([47.5, 16.0], 6);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors'
    }).addTo(this.map);
  }

  loadVehicles() {
    this.vehicleService.getActiveVehicles().subscribe(data => {
      this.vehicles = data;
      this.updateMap();
    });
  }

  updateMap() {
    if (!this.map) return;

    const activeIds = this.vehicles.map(v => v.id);

    Object.keys(this.markers).forEach(id => {
      if (!activeIds.includes(Number(id))) {
        this.map.removeLayer(this.markers[id]);
        delete this.markers[id];
      }
    });

    this.vehicles.forEach(v => {
      if (!v.currentLatitude || !v.currentLongitude) return;

      const lat = v.currentLatitude;
      const lng = v.currentLongitude;

      const customIcon = L.divIcon({
        className: 'custom-pin',
        html: `
          <div style="position: relative; width: 40px; height: auto;">
              <div class="pin-inner">
                <i class="fas fa-car" style="color: #00B0F0;"></i>
                <span class="pin-status online"></span>
              </div>
              <div class="plate-label">${v.licensePlate}</div>
          </div>
        `,
        iconSize: [80, 70],
        iconAnchor: [40, 40],
        popupAnchor: [0, -50]
      });

      if (this.markers[v.id]) {
        this.markers[v.id].setLatLng([lat, lng]);
        this.markers[v.id].setIcon(customIcon);
      } else {
        const marker = L.marker([lat, lng], { icon: customIcon })
          .bindPopup(`
            <div style="text-align: center;">
              <b style="color: #001E50;">${v.model.make.name} ${v.model.name}</b><br>
              <span style="background: #eee; padding: 2px 5px; border-radius: 4px; font-size: 12px;">${v.licensePlate}</span>
            </div>
          `)
          .addTo(this.map);

        this.markers[v.id] = marker;
      }
    });

    if (this.vehicles.length > 0) {
      const markerArray = Object.values(this.markers) as L.Marker[];
      const group = L.featureGroup(markerArray);

      this.map.fitBounds(group.getBounds().pad(1.0), {
        maxZoom: 20,
        animate: true
      });
    }
  }

  getOnlineCount() {
    return Array.isArray(this.vehicles) ? this.vehicles.length : 0;
  }

  changePassword() {
    if (this.passwordForm.invalid) return;

    const { newPassword, confirmPassword } = this.passwordForm.value;

    if (!newPassword || !confirmPassword) return;

    this.authService.changePassword(newPassword).subscribe({
      next: () => {
        this.snackBar.open('Password changed successfully!', 'Close', {duration: 3000, panelClass: ['snackbar-custom']});
        this.authService.logout();
        this.router.navigate(['/login']);
      },
      error: (err) => alert('Error changing password')
    });
  }

  onConfirmFocus() {
    const newPassword = this.passwordForm.get('newPassword');
    if (newPassword && newPassword.invalid) {
      newPassword.markAsTouched();
    }
  }

  togglePasswordVisibility() {
    this.isPasswordVisible = !this.isPasswordVisible;
    this.passwordFieldType = this.isPasswordVisible ? 'text' : 'password';
  }
}
