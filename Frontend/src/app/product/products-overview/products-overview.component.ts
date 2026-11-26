import {Component, EventEmitter, Input, Output, SimpleChanges} from '@angular/core';
import {Product} from "../product.model";
import {ProductCategory} from "../../enum/product-category";
import {Router} from "@angular/router";
import {ProductService} from "../product.service";
import {ConfirmDialogComponent} from "../../shared/confirm-dialog/confirm-dialog.component";
import {MatDialog} from "@angular/material/dialog";
import {Subject, Subscription} from "rxjs";
import {debounceTime, distinctUntilChanged} from "rxjs/operators";

@Component({
    selector: 'app-products-overview',
    standalone: false,
    templateUrl: './products-overview.component.html',
    styleUrl: './products-overview.component.css'
})
export class ProductsOverviewComponent {
    @Input() embeddedMode: boolean = false;
    @Input() filterFactoryId?: number;
    @Output() productSelected = new EventEmitter<Product>();

    products: Product[] = [];
    dropdownOpen = false;
    categories: string[] = [];
    filteredCategories: string[] = [];
    selectedCategories: string[] = [];
    categoryFilter = '';

    selectedProductId: number | null = null;

    searchTerm: string = '';
    page = 0;
    size = 10;
    totalPages = 0;
    totalElements = 0;

    private searchSubject = new Subject<string>();

    constructor(
        private router: Router,
        private dialog: MatDialog,
        private productService: ProductService
    ) {}

    ngOnInit(): void {
        this.categories = Object.values(ProductCategory);
        this.filteredCategories = [...this.categories];

        // search debounce
        this.searchSubject.pipe(
            debounceTime(400),
            distinctUntilChanged()
        ).subscribe(term => {
            this.searchTerm = term;
            this.page = 0;
            this.loadProducts();
        });

        if (!this.embeddedMode) {
            this.loadProducts();
        }
    }


    ngOnChanges(changes: SimpleChanges): void {
        if (changes['filterFactoryId'] && changes['filterFactoryId'].currentValue) {
            this.page = 0;
            this.loadProducts();
        }
    }


    loadProducts() {
        const params = {
            page: this.page,
            size: this.size,
            search: this.searchTerm || undefined,
            categories: this.selectedCategories.length > 0 ? this.selectedCategories : undefined,
            factoryId: this.filterFactoryId ?? undefined
        };

        this.productService.getProducts(params).subscribe({
            next: (res) => {
                this.products = res.content;
                this.totalPages = res.totalPages;
                this.totalElements = res.totalElements;
            },
            error: (err) => console.error('Load Error:', err)
        });
    }


    onRowClick(product: Product) {
        if (this.embeddedMode) {
            this.selectedProductId = product.id;
            this.productSelected.emit(product);
        }
    }



    toggleDropdown() {
        this.dropdownOpen = !this.dropdownOpen;
    }

    isSelected(cat: string) {
        return this.selectedCategories.includes(cat);
    }

    toggleOption(cat: string, event?: Event) {
        if (event) event.stopPropagation();
        const idx = this.selectedCategories.indexOf(cat);
        if (idx === -1) this.selectedCategories.push(cat);
        else this.selectedCategories.splice(idx, 1);
    }

    clearCategories() {
        this.selectedCategories = [];
        this.applyFilters();
    }

    applyAndClose() {
        this.applyFilters();
        this.dropdownOpen = false;
    }

    applyFilters() {
        this.page = 0;
        this.loadProducts();
    }

    changePage(newPage: number) {
        if (newPage < 0 || newPage >= this.totalPages) return;
        this.page = newPage;
        this.loadProducts();
    }

    editProduct(productId: number) {
        this.router.navigate([`/products/edit/${productId}`]);
    }

    deleteProduct(productId: number, productName: string): void {
        const dialogRef = this.dialog.open(ConfirmDialogComponent, {
            panelClass: 'confirm-dialog',
            data: { name: productName }
        });

        dialogRef.afterClosed().subscribe(result => {
            if (result) {
                this.productService.delete(productId).subscribe(() => {
                    this.products = this.products.filter(p => p.id !== productId);
                });
            }
        });
    }

    onCategoryFilterChange() {
        const term = this.categoryFilter.toLowerCase();
        this.filteredCategories = this.categories.filter(cat =>
            cat.toLowerCase().includes(term)
        );
    }

    createProduct() {
        this.router.navigate(['/products/new']);
    }

    viewDetails(id: number) {
        this.router.navigate(['/products', id]);
    }


    onSearchInput(event: Event) {
        const value = (event.target as HTMLInputElement).value;
        this.searchSubject.next(value);
    }

}
