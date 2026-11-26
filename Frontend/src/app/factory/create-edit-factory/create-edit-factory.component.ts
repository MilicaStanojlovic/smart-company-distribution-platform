import {Component, NgZone} from '@angular/core';
import {CompanyService} from "../../company/company.service";
import {ActivatedRoute, Router} from "@angular/router";
import * as L from "leaflet";
import {FactoryService} from "../factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {NgForm} from "@angular/forms";
import {Chart, LineController, LineElement, PointElement, LinearScale, Title, CategoryScale, Filler, Tooltip, Legend}
    from "chart.js";
Chart.register(
    LineController,
    LineElement,
    PointElement,
    LinearScale,
    CategoryScale,
    Title,
    Filler,
    Tooltip,
    Legend
);

@Component({
    selector: 'app-create-edit-factory',
    standalone: false,
    templateUrl: './create-edit-factory.component.html',
    styleUrl: './create-edit-factory.component.css'
})
export class CreateEditFactoryComponent {
    mode: 'create' | 'edit' | 'view' = 'create';
    isReadonly: boolean = false;

    factoryId?: number;
    name: string = '';
    address: string = '';
    selectedLocationId: number | null = null;
    locations: any[] = [];
    latitude: number | null = null;
    longitude: number | null = null;
    originalFactory: any;

    existingImages: string[] = [];
    newImages: File[] = [];
    newImagePreviews: string[] = [];

    submitted: boolean = false;

    selectedProduct: any = null;
    selectedProductId: number | null = null;

    timeRange: string = '7D';
    startDate: string = '';
    endDate: string = '';
    periodTotal: number = 0;

    private chart: any;
    private map: any;
    private marker: any;
    private cityMarkerMap = new Map<number, L.CircleMarker>();

    private readonly COLOR_DEFAULT = '#001E50';
    private readonly COLOR_SELECTED = '#00B0F0';


    constructor(
        private zone: NgZone,
        private router: Router,
        private snackBar: MatSnackBar,
        private route: ActivatedRoute,
        private factoryService: FactoryService,
        private companyService: CompanyService,
    ) {}


    ngOnInit(): void {
        this.initMap();
        this.loadLocations();

        const id = this.route.snapshot.paramMap.get('id');
        const routeMode = this.route.snapshot.data['mode'];

        if (id) {
            this.factoryId = +id;
            this.mode = routeMode ?? 'edit';
            this.isReadonly = this.mode === 'view';
            this.loadFactory(this.factoryId);
        }
        else {
            this.mode = 'create';
        }
    }


    selectProduct(product: any) {
        this.selectedProduct = product;
        this.selectedProductId = product.id;
        this.loadAnalytics();
    }


    onRangeChange() {
        if (this.timeRange === 'CUSTOM') {
            if (!this.startDate || !this.endDate) return;

            const start = new Date(this.startDate);
            const end = new Date(this.endDate);
            const diffInDays = (end.getTime() - start.getTime()) / (1000 * 3600 * 24);

            if (diffInDays < 0) {
                this.snackBar.open('End date must be after start date!', 'Close',
                    { duration: 3000, panelClass: ['snackbar-custom'] });
                return;
            }
            if (diffInDays > 365) {
                this.snackBar.open('Range cannot exceed 1 year!', 'Close', { duration: 3000, panelClass: ['snackbar-custom'] });
                return;
            }
        }
        this.loadAnalytics();
    }


    loadAnalytics() {
        if (!this.selectedProductId || !this.factoryId) return;

        this.factoryService
            .getProductionStats(
                this.factoryId,
                this.selectedProductId,
                this.timeRange,
                this.startDate,
                this.endDate
            )
            .subscribe({
                next: (data: any) => {
                    this.periodTotal = data.periodTotal;
                    this.renderChart(data.series);
                },
                error: (err) => {
                    this.snackBar.open('Error loading analytics!', 'Close', { duration: 2000, panelClass: ['snackbar-custom'] });
                }
            });
    }


    loadFactory(id: number) {
        this.factoryService.getById(id).subscribe(factory => {
            this.originalFactory = structuredClone(factory);

            this.name = factory.name;
            this.address = factory.address;

            if (factory.location) {
                this.selectedLocationId = factory.location.id;

                if (factory.location?.latitude != null && factory.location?.longitude != null) {
                    this.setMarker(factory.location.latitude, factory.location.longitude);
                }
            }

            if (factory.pictures && factory.pictures.length > 0) {
                this.existingImages = [...factory.pictures]; // URLs
            }
            this.newImages = [];
            this.newImagePreviews = [];

            this.updateMapColors();
        });
    }


    loadLocations() {
        this.companyService.getLocations().subscribe(data => {
            this.locations = data;
            this.drawCityMarkers();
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


    removeImage(index: number, isExisting: boolean) {
        if (this.mode === 'view') return;

        if (isExisting) {
            this.existingImages.splice(index, 1);
        } else {
            this.newImages.splice(index, 1);
            this.newImagePreviews.splice(index, 1);
        }
    }


    onSubmit(form: NgForm) {
        this.submitted = true;

        if (!this.isFormCompletelyValid(form)) {
            return;
        }

        const formData = this.buildFormData();

        if (this.mode === 'create') {
            this.createFactory(form, formData);
        } else {
            this.updateFactory(form, formData);
        }
    }


    cancel() {
        this.router.navigate(['/factories']);
    }


    openEdit() {
        this.router.navigate(['/factories/edit', this.factoryId]);
    }


    hasChanges(): boolean {
        if (!this.originalFactory) return false;

        const originalImageCount = this.originalFactory.pictures?.length ?? 0;
        const currentImageCount =
            this.existingImages.length + this.newImages.length;

        return (
            this.name !== this.originalFactory.name ||
            this.address !== this.originalFactory.address ||
            this.selectedLocationId !== this.originalFactory.location?.id ||
            this.latitude !== this.originalFactory.location?.latitude ||
            this.longitude !== this.originalFactory.location?.longitude ||
            currentImageCount !== originalImageCount
        );
    }


    isFormCompletelyValid(form: NgForm): boolean {
        const baseValid =
            !!form.valid &&
            this.name.length >= 3 &&
            this.address.length >= 5 &&
            this.selectedLocationId !== null;

        const imagesValid = (this.existingImages.length + this.newImages.length) > 0;

        if (this.mode === 'create') {
            return baseValid && this.newImages.length > 0;
        }

        return baseValid && imagesValid && this.hasChanges();
    }


    onFileSelect(event: any) {
        if (!event.target.files) return;

        const files = Array.from(event.target.files) as File[];

        this.newImages.push(...files);

        files.forEach(file => {
            const reader = new FileReader();
            reader.onload = () => {
                this.newImagePreviews.push(reader.result as string);
            };
            reader.readAsDataURL(file);
        });

        event.target.value = '';
    }


    private renderChart(series: any[]) {
        setTimeout(() => {
            const ctx = document.getElementById('productionChart') as HTMLCanvasElement;
            if (!ctx) return;

            if (this.chart) {
                this.chart.destroy();
            }

            this.chart = new Chart(ctx, {
                type: 'line',
                data: {
                    labels: series.map(s => s.label),
                    datasets: [{
                        label: 'Units produced',
                        data: series.map(s => s.value),
                        borderColor: '#00B0F0',
                        backgroundColor: 'rgba(0, 176, 240, 0.1)',
                        borderWidth: 3,
                        fill: true,
                        tension: 0.3,
                        pointBackgroundColor: '#001E50'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            backgroundColor: '#001E50',
                            titleColor: '#fff',
                            bodyColor: '#fff',
                            displayColors: false
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: { stepSize: 1 }
                        }
                    }
                }
            });
        }, 0);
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


    private setMarker(lat: number, lng: number) {
        this.latitude = lat;
        this.longitude = lng;
        if (this.marker) this.map.removeLayer(this.marker);
        this.marker = L.marker([lat, lng]).addTo(this.map);
    }


    private buildFormData(): FormData {
        const formData = new FormData();

        formData.append('name', this.name);
        formData.append('address', this.address);
        formData.append('locationId', this.selectedLocationId!.toString());
        this.newImages.forEach(img => formData.append('images', img));
        this.existingImages.forEach(img => formData.append('existingPictures', img));
        if (this.latitude != null && this.longitude != null) {
            formData.append('latitude', this.latitude.toString());
            formData.append('longitude', this.longitude.toString());
        }

        return formData;
    }


    private createFactory(form: NgForm, formData: FormData) {
        this.factoryService.create(formData).subscribe({
            next: () => {
                this.afterSuccess(form, 'Successfully created factory!');
            },
            error: () => {
                this.afterError('Failed to create factory!');
            }
        });
    }


    private updateFactory(form: NgForm, formData: FormData) {
        this.factoryService.update(this.factoryId!, formData).subscribe({
            next: () => {
                this.afterSuccess(form, 'Successfully updated factory!');
            },
            error: () => {
                this.afterError('Failed to update factory!');
            }
        });
    }


    private afterSuccess(form: NgForm, message: string) {
        form.resetForm();
        this.submitted = false;

        this.newImages = [];
        this.newImagePreviews = [];
        this.existingImages = [];

        this.latitude = null;
        this.longitude = null;

        this.snackBar.open(message, 'Close', {
            duration: 2500,
            panelClass: ['snackbar-custom']
        });

        this.router.navigate(['/factories']);
    }


    private afterError(message: string) {
        this.snackBar.open(message, 'Close', {
            duration: 2500,
            panelClass: ['snackbar-custom']
        });
    }

}
