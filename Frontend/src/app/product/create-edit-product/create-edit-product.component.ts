import { Component } from '@angular/core';
import {ProductService} from "../product.service";
import {ProductCategory} from "../../enum/product-category";
import {NgForm} from "@angular/forms";
import {FactoryOption} from "../../factory/factory.model";
import {Subject} from "rxjs";
import {debounceTime, distinctUntilChanged, switchMap} from "rxjs/operators";
import {FactoryService} from "../../factory/factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {ActivatedRoute, Router} from "@angular/router";


@Component({
  selector: 'app-create-edit-product',
  standalone: false,
  templateUrl: './create-edit-product.component.html',
  styleUrl: './create-edit-product.component.css'
})
export class CreateEditProductComponent {
    mode: 'create' | 'edit' | 'view' = 'create';
    isReadonly = false;

    productId?: number;

    categories: string[] = [];

    name: string = '';
    description: string = '';
    selectedCategory: string | null = null;
    price: number | null = null;
    weight: number | null = null;
    forSale: boolean = false;
    selectedImage: File | null = null;
    imageError: string | null = null;
    existingImageUrl: string = '';
    imagePreview: string | null = null;

    factorySearchTerm: string = '';
    filteredFactories: FactoryOption[] = [];
    selectedFactories: FactoryOption[] = [];
    factoriesTouched = false;

    submitted = false;

    originalProduct: any;

    private searchTerms = new Subject<string>();

    constructor(private router: Router,
                private snackBar: MatSnackBar,
                private route: ActivatedRoute,
                private productService: ProductService,
                private factoryService: FactoryService) {}


    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id');
        const routeMode = this.route.snapshot.data['mode'];  // 'view' | 'edit'

        if (id) {
            this.productId = +id;
            this.mode = routeMode ?? 'edit';
            this.isReadonly = this.mode === 'view';
            this.loadProduct(this.productId);
        }
        else {
            this.mode = 'create';
        }

        this.categories = Object.values(ProductCategory);

        if (!this.isReadonly) {
            this.initFactorySearch();
        }

    }


    private initFactorySearch() {
        this.searchTerms.pipe(
            debounceTime(400),
            distinctUntilChanged(),
            switchMap(term => term ? this.factoryService.searchFactories(term) : [])
        ).subscribe(result => {
            this.filteredFactories = result.filter(f =>
                !this.selectedFactories.some(sf => sf.id === f.id)
            );
        });
    }


    loadProduct(id: number) {
        this.productService.getById(id).subscribe(product => {
            this.originalProduct = structuredClone(product);

            this.name = product.name;
            this.description = product.description;
            this.price = product.price;
            this.weight = product.weight;
            this.selectedCategory = product.category;
            this.forSale = product.forSale;
            this.selectedFactories = product.factories;
            this.existingImageUrl = product.imageUrl;
        })
    }


    onFactorySearch(event: any) {
        if (!this.factoriesTouched) this.factoriesTouched = true;

        const term = event.target.value.trim();
        this.searchTerms.next(term);
    }


    addFactory(factory: FactoryOption) {
        this.selectedFactories.push(factory);
        this.factorySearchTerm = '';
        this.filteredFactories = [];
    }


    removeFactory(index: number) {
        this.selectedFactories.splice(index, 1);
    }


    onSubmit(form: NgForm) {
        this.submitted = true;

        if (!this.isFormCompletelyValid(form)) {
            return;
        }

        const formData = this.buildFormData();

        if (this.mode === 'create') {
            this.createProduct(form, formData);
        } else {
            this.updateProduct(form, formData);
        }
    }


    cancel() {
        this.router.navigate(['/products'])
    }


    onImageSelected(event: any) {
        const file = event.target.files?.[0];

        if (!file) return;

        if (this.selectedImage) {
            this.imageError = 'Only one image can be uploaded.';
            return;
        }

        this.selectedImage = file;
        this.imageError = null;

        const reader = new FileReader();
        reader.onload = () => {
            this.imagePreview = reader.result as string;
        };

        reader.readAsDataURL(file);
    }


    removeImage() {
        this.selectedImage = null;
        this.imagePreview = null;
        this.imageError = null;
        this.existingImageUrl = '';
    }


    isFormCompletelyValid(form: NgForm): boolean {

        const baseValid =
            !!form.valid &&
            !!this.name &&
            !!this.description &&
            this.selectedCategory != null &&
            this.price != null &&
            this.weight != null &&
            this.selectedFactories.length > 0;

        const hasImage = !!this.selectedImage || !!this.existingImageUrl;

        if (this.mode === 'create') {
            return baseValid && !!this.selectedImage;
        }

        return baseValid && hasImage && this.hasChanges();
    }


    hasChanges(): boolean {
        if (!this.originalProduct) return false;

        return (
            this.name !== this.originalProduct.name ||
            this.description !== this.originalProduct.description ||
            this.price !== this.originalProduct.price ||
            this.weight !== this.originalProduct.weight ||
            this.selectedCategory !== this.originalProduct.category ||
            this.forSale !== this.originalProduct.forSale ||
            this.selectedImage !== null || this.existingImageUrl !== this.originalProduct.imageUrl ||
            this.factoriesChanged()
        );
    }


    factoriesChanged(): boolean {
        const originalIds = this.originalProduct.factories.map((f: any) => f.id).sort();
        const currentIds = this.selectedFactories.map(f => f.id).sort();

        return JSON.stringify(originalIds) !== JSON.stringify(currentIds);
    }


    openEdit() {
        this.router.navigate(['/products/edit', this.productId]);
    }


    hasValidImage(): boolean {
        return !!this.selectedImage || !!this.existingImageUrl;
    }


    private buildFormData(): FormData {
        const formData = new FormData();

        formData.append('name', this.name);
        formData.append('description', this.description);
        formData.append('price', String(this.price));
        formData.append('weight', String(this.weight));
        formData.append('category', this.selectedCategory!);
        formData.append('forSale', String(this.forSale));

        this.selectedFactories.forEach(f =>
            formData.append('factoryIds', f.id.toString())
        );

        if (this.selectedImage) {
            formData.append('image', this.selectedImage);
        }

        return formData;
    }


    private createProduct(form: NgForm, formData: FormData) {
        this.productService.create(formData).subscribe({
            next: () => {
                this.afterSuccess(form, 'Successfully created product!');
            },
            error: () => {
                this.afterError('Failed to create product!');
            }
        });
    }


    private updateProduct(form: NgForm, formData: FormData) {
        this.productService.update(this.productId!, formData).subscribe({
            next: () => {
                this.afterSuccess(form, 'Successfully updated product!');
            },
            error: () => {
                this.afterError('Failed to update product!');
            }
        });
    }


    private afterSuccess(form: NgForm, message: string) {
        form.resetForm();
        this.submitted = false;

        this.selectedImage = null;
        this.imagePreview = null;
        this.existingImageUrl = '';
        this.selectedFactories = [];
        this.factorySearchTerm = '';
        this.filteredFactories = [];

        this.snackBar.open(message, 'Close', {
            duration: 2500,
            panelClass: ['snackbar-custom']
        });

        this.router.navigate(['/products']);
    }


    private afterError(message: string) {
        this.snackBar.open(message, 'Close', {
            duration: 2500,
            panelClass: ['snackbar-custom']
        });
    }

}
