import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router'; 
import { VehicleService } from '../vehicle.service';

@Component({
  selector: 'app-add-vehicle',
  standalone: false,
  templateUrl: './add-vehicle.component.html',
  styleUrl: './add-vehicle.component.css'
})
export class AddVehicleComponent implements OnInit {
  
  isEditMode: boolean = false;
  vehicleId: number | null = null;

  makes: any[] = [];
  models: any[] = [];
  
  selectedMakeId: number | null = null;
  selectedModelId: number | null = null;
  licensePlate: string = '';
  maxWeight: number | null = null;
  
  selectedImages: File[] = []; 
  imagePreviews: string[] = []; 
  existingImagesCount: number = 0; 

  constructor(
    private vehicleService: VehicleService, 
    private router: Router,
    private route: ActivatedRoute 
  ) {}

  ngOnInit() {
    this.vehicleService.getMakes().subscribe(data => this.makes = data);

    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.isEditMode = true;
        this.vehicleId = Number(id);
        this.loadVehicleData(this.vehicleId);
      }
    });
  }

  loadVehicleData(id: number) {
    this.vehicleService.getVehicleById(id).subscribe(vehicle => {

      this.licensePlate = vehicle.licensePlate;
      this.maxWeight = vehicle.maxWeight;
      
      if (vehicle.model) {
        this.selectedMakeId = vehicle.model.make.id;
        
        this.vehicleService.getModelsByMake(this.selectedMakeId!).subscribe(models => {
          this.models = models;
          this.selectedModelId = vehicle.model.id;
        });
      }

      if (vehicle.pictures && vehicle.pictures.length > 0) {
        this.imagePreviews = [...vehicle.pictures]; 
        this.existingImagesCount = this.imagePreviews.length; 
      } else {
        this.imagePreviews = [];
        this.existingImagesCount = 0;
      }
    });
  }

  onMakeSelect() {
    this.selectedModelId = null;
    this.models = []; 
    if (this.selectedMakeId) {
      this.vehicleService.getModelsByMake(this.selectedMakeId).subscribe(data => {
        this.models = data;
      });
    }
  }
  
  onFileSelect(event: any) {
    if (event.target.files) {
      const files = Array.from(event.target.files) as File[];
      
      this.selectedImages.push(...files);
      
      files.forEach(file => {
        const reader = new FileReader();
        reader.onload = (e: any) => this.imagePreviews.push(e.target.result);
        reader.readAsDataURL(file);
      });
    }
  }

  removeImage(index: number) {

    if (index < this.existingImagesCount) {
      this.imagePreviews.splice(index, 1);
      this.existingImagesCount--; 
    } else {
      const newImageIndex = index - this.existingImagesCount;
      
      this.selectedImages.splice(newImageIndex, 1); 
      this.imagePreviews.splice(index, 1); 
    }
  }

  onSubmit() {
    if (!this.selectedModelId && !this.isEditMode) return;

    const formData = new FormData();
    formData.append('licensePlate', this.licensePlate);
    formData.append('maxWeight', (this.maxWeight ?? 0).toString());
    
    if (this.selectedModelId) {
        formData.append('modelId', this.selectedModelId.toString());
    }

    this.selectedImages.forEach(f => formData.append('images', f));

    this.imagePreviews.forEach(preview => {
      if (typeof preview === 'string' && preview.startsWith('http')) {
        formData.append('retainedImages', preview);
      }
    });

    if (this.isEditMode && this.vehicleId) {
      this.vehicleService.updateVehicle(this.vehicleId, formData).subscribe(() => {
        alert('Vehicle Updated!');
        this.router.navigate(['/vehicles']); 
      });
    } else {
      this.vehicleService.createVehicle(formData).subscribe(() => {
        alert('Vehicle Created!');
        this.router.navigate(['/vehicles']);
      });
    }
  }
}