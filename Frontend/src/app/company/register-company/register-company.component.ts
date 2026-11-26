import { Component, OnInit, NgZone } from '@angular/core';
import { CompanyService } from '../company.service';
import * as L from 'leaflet';
import { Router } from '@angular/router';

@Component({
  selector: 'app-register-company',
  templateUrl: './register-company.component.html',
  styleUrl: './register-company.component.css',
  standalone: false
})
export class RegisterCompanyComponent implements OnInit {

  name: string = '';
  address: string = '';
  selectedLocationId: number | null = null; 
  
  submitted: boolean = false;
  locations: any[] = [];
  
  latitude: number | null = null;
  longitude: number | null = null;

  selectedImages: File[] = [];
  selectedDocs: File[] = [];

  private map: any;
  private marker: any; 
  private cityMarkerMap = new Map<number, L.CircleMarker>();

  private readonly COLOR_DEFAULT = '#001E50'; 
  private readonly COLOR_SELECTED = '#00B0F0'; 

  constructor(
    private companyService: CompanyService,
    private zone: NgZone,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initMap();
    this.loadLocations();
  }

  private initMap(): void {
    this.map = L.map('map').setView([48.1351, 11.5820], 5); 
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    this.map.on('click', (e: any) => {
      this.zone.run(() => {
        this.setMarker(e.latlng.lat, e.latlng.lng);
      });
    });
  }

  loadLocations() {
    this.companyService.getLocations().subscribe(data => {
      this.locations = data;
      this.drawCityMarkers();
    });
  }

  private drawCityMarkers() {
    if (!this.map) return;

    this.locations.forEach(loc => {
      if (loc.latitude && loc.longitude) {
        
        const isSelected = (this.selectedLocationId === loc.id);

        const cityMarker = L.circleMarker([loc.latitude, loc.longitude], {
          radius: 8,
          fillColor: isSelected ? this.COLOR_SELECTED : this.COLOR_DEFAULT, 
          color: "#fff",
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

  updateMapColors() {
    this.cityMarkerMap.forEach((marker, id) => {
      if (id === this.selectedLocationId) {
        marker.setStyle({ fillColor: this.COLOR_SELECTED });
      } else {
        marker.setStyle({ fillColor: this.COLOR_DEFAULT });
      }
    });
  }

  onLocationChange() {
    this.updateMapColors();
  }

  private setMarker(lat: number, lng: number) {
    this.latitude = lat;
    this.longitude = lng;
    if (this.marker) this.map.removeLayer(this.marker);
    this.marker = L.marker([lat, lng]).addTo(this.map);
  }

  onImagesSelected(event: any) {
    if (event.target.files && event.target.files.length > 0) {
      const rawFiles = Array.from(event.target.files) as File[];
      
      const uniqueFiles = this.processFilesWithUniqueNames(rawFiles, this.selectedImages);
      
      this.selectedImages = [...this.selectedImages, ...uniqueFiles];
      
      event.target.value = ''; 
    }
  }

  onDocsSelected(event: any) {
    if (event.target.files && event.target.files.length > 0) {
      const rawFiles = Array.from(event.target.files) as File[];
      
      const uniqueFiles = this.processFilesWithUniqueNames(rawFiles, this.selectedDocs);
      
      this.selectedDocs = [...this.selectedDocs, ...uniqueFiles];
      
      event.target.value = '';
    }
  }

  formValid(): boolean {
    const basicValid = 
        this.name?.length >= 3 &&
        this.address?.length >= 5 &&
        this.selectedLocationId !== null;

    const filesValid = 
        this.selectedImages.length > 0 && 
        this.selectedDocs.length > 0;

    return basicValid && filesValid;
  }

  onSubmit() {
    this.submitted = true; 

    if (!this.formValid()) {
      return;
    }

    const formData = new FormData();
    formData.append('name', this.name);
    formData.append('address', this.address);

    if (this.selectedLocationId) {
        formData.append('locationIds', this.selectedLocationId.toString());
    }

    this.selectedImages.forEach(f => formData.append('images', f));
    this.selectedDocs.forEach(f => formData.append('documents', f));

    this.companyService.registerCompany(formData).subscribe({
      next: () => {
        alert('Zahtev uspešno poslat!');
        this.submitted = false;
        this.router.navigate(['/companies']);

      },
      error: (err) => {
        console.error(err);
        alert('Došlo je do greške prilikom slanja.');
      }
    });
  }

  removeImage(index: number) {
    this.selectedImages.splice(index, 1);
  }

  removeDoc(index: number) {
    this.selectedDocs.splice(index, 1);
  }

  private processFilesWithUniqueNames(newFiles: File[], currentList: File[]): File[] {
    const processedFiles: File[] = [];
    
    const takenNames = new Set(currentList.map(f => f.name));

    for (const file of newFiles) {
      let finalName = file.name;
      let counter = 1;

      while (takenNames.has(finalName)) {
        const dotIndex = file.name.lastIndexOf('.');
        
        let nameWithoutExt = file.name;
        let extension = '';

        if (dotIndex !== -1) {
          nameWithoutExt = file.name.substring(0, dotIndex);
          extension = file.name.substring(dotIndex);
        }

        finalName = `${nameWithoutExt}(${counter})${extension}`;
        counter++;
      }

      const renamedFile = new File([file], finalName, { type: file.type });
      
      takenNames.add(finalName);
      processedFiles.push(renamedFile);
    }

    return processedFiles;
  }
}