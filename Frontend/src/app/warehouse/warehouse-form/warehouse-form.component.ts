import { Component, OnInit, NgZone } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import * as L from 'leaflet';
import { WarehouseService } from '../warehouse.service';
import { Warehouse, WarehouseSector } from '../warehouse.model';
import { LocationService } from '../../location/location.service'; // ili gde god ti je servis
                                       
@Component({
  selector: 'app-warehouse-form',
  standalone: false,
  templateUrl: './warehouse-form.component.html',
  styleUrls: ['./warehouse-form.component.css']
})
export class WarehouseFormComponent implements OnInit {

  // forma polja (template-driven, kao kod register-company)
  name = '';
  address = '';
  selectedLocationId: number | null = null;

  submitted = false;

  locations: any[] = [];

  // mape
  private map: any;
  private marker: any;
  private cityMarkerMap = new Map<number, L.CircleMarker>();
  private readonly COLOR_DEFAULT = '#001E50';
  private readonly COLOR_SELECTED = '#00B0F0';

  // slike
  selectedImages: File[] = [];

  // sektori
  sectors: WarehouseSector[] = [];

  editingId?: number;
  isEdit = false;

  constructor(
    private warehouseService: WarehouseService,
    private locationService: LocationService,
    private zone: NgZone,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    // this.editingId = Number(this.route.snapshot.paramMap.get('id')) || undefined;
    // this.isEdit = !!this.editingId;

    // this.initMap();
    // this.loadLocations();

    // if (this.isEdit) {
    //   this.loadWarehouse(this.editingId!);
    // }
    this.editingId = Number(this.route.snapshot.paramMap.get('id')) || undefined;
  this.isEdit = !!this.editingId;

  this.initMap();

  this.locationService.getLocations().subscribe(data => {
    this.locations = data;
    this.drawCityMarkers();

    if (this.isEdit) {
      this.loadWarehouse(this.editingId!);
    }
  });
  }

  private initMap(): void {
    this.map = L.map('warehouseMap').setView([48.1351, 11.5820], 5);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    this.map.on('click', (e: any) => {
      // Ako želiš da korisnik može da stavi marker posebno za magacin
      this.zone.run(() => {
        this.setMarker(e.latlng.lat, e.latlng.lng);
      });
    });
  }

  private setMarker(lat: number, lng: number): void {
    if (this.marker) this.map.removeLayer(this.marker);
    this.marker = L.marker([lat, lng]).addTo(this.map);
  }

  loadLocations(): void {
    this.locationService.getLocations().subscribe(data => {
      this.locations = data;
      this.drawCityMarkers();
    });
  }

  private drawCityMarkers(): void {
    if (!this.map) return;

    this.locations.forEach(loc => {
      if (loc.latitude && loc.longitude) {
        const isSelected = (this.selectedLocationId === loc.id);
        const cityMarker = L.circleMarker([loc.latitude, loc.longitude], {
          radius: 8,
          fillColor: isSelected ? this.COLOR_SELECTED : this.COLOR_DEFAULT,
          color: '#fff',
          weight: 2,
          opacity: 1,
          fillOpacity: 0.9
        }).addTo(this.map);

        cityMarker.bindTooltip(`<b>${loc.city}</b>, ${loc.country}`);

        cityMarker.on('click', (e: any) => {
          L.DomEvent.stopPropagation(e);
          this.zone.run(() => {
            this.selectedLocationId = loc.id;
            this.updateMapColors();
          });
        });

        this.cityMarkerMap.set(loc.id, cityMarker);
      }
    });
  }

  updateMapColors(): void {
    this.cityMarkerMap.forEach((marker, id) => {
      if (id === this.selectedLocationId) {
        marker.setStyle({ fillColor: this.COLOR_SELECTED });
      } else {
        marker.setStyle({ fillColor: this.COLOR_DEFAULT });
      }
    });
  }

  onLocationChange(): void {
    this.updateMapColors();
  }

  onImagesSelected(event: any): void {
    if (event.target.files && event.target.files.length > 0) {
      const rawFiles = Array.from(event.target.files) as File[];
      this.selectedImages = [...this.selectedImages, ...rawFiles];
      event.target.value = '';
    }
  }

  removeImage(index: number): void {
    this.selectedImages.splice(index, 1);
  }

  addSector(): void {
    this.sectors.push({ name: '', description: '' });
  }

  removeSector(index: number): void {
    const sector = this.sectors[index];
    if (sector.id) {
      sector.toDelete = true;
    } else {
      this.sectors.splice(index, 1);
    }
  }

  loadWarehouse(id: number): void {
    this.warehouseService.getWarehouse(id).subscribe((w: Warehouse) => {
      this.name = w.name;
      this.address = w.address;

      // Nađi odgovarajuću Location po city/country ako treba
      const loc = this.locations.find(l => l.city === w.city && l.country === w.country);
      if (loc) {
        this.selectedLocationId = loc.id;
        this.updateMapColors();
      }

      this.sectors = w.sectors || [];

      if (w.latitude && w.longitude) {
        this.setMarker(w.latitude, w.longitude);
        this.map.setView([w.latitude, w.longitude], 10);
      }
    });
  }

  formValid(): boolean {
    const basicValid =
      this.name?.length >= 3 &&
      this.address?.length >= 5 &&
      this.selectedLocationId !== null;

    // slike nisu striktno zahtevane u specifikaciji, ali možeš da tražiš min 1 kao kod firme
    return basicValid;
  }

  onSubmit(): void {
    this.submitted = true;
    if (!this.formValid()) return;

    const payload = {
      name: this.name,
      address: this.address,
      locationId: this.selectedLocationId!,
      sectors: this.sectors
    };

    const request$ = this.isEdit
      ? this.warehouseService.updateWarehouse(this.editingId!, payload, this.selectedImages)
      : this.warehouseService.createWarehouse(payload, this.selectedImages);

    request$.subscribe({
      next: () => {
        alert('Warehouse saved successfully.');
        this.router.navigate(['/warehouses']);
      },
      error: err => {
        console.error(err);
        alert('Error saving warehouse.');
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/warehouses']);
  }
}
