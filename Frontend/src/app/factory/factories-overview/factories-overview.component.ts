import { Component } from '@angular/core';
import {Router} from "@angular/router";
import {MatDialog} from "@angular/material/dialog";
import {ConfirmDialogComponent} from "../../shared/confirm-dialog/confirm-dialog.component";
import {Factory} from "../factory.model";
import {FactoryService} from "../factory.service";
import {Subject, Subscription} from "rxjs";
import {debounceTime, distinctUntilChanged} from "rxjs/operators";

@Component({
    selector: 'app-factories-overview',
    standalone: false,
    templateUrl: './factories-overview.component.html',
    styleUrl: './factories-overview.component.css'
})
export class FactoriesOverviewComponent {
    factories: Factory[] = [];

    searchTerm: string = '';
    page = 0;
    size = 10;
    totalPages = 0;
    totalElements = 0;

    private searchSubject = new Subject<string>();

    constructor(
        private router: Router,
        private dialog: MatDialog,
        private factoryService: FactoryService
    ) {}


    ngOnInit(): void {
        this.searchSubject.pipe(
            debounceTime(400),
            distinctUntilChanged()
        ).subscribe(term => {
            this.searchTerm = term;
            this.applyFilters();
        });

        this.loadFactories();
    }


    loadFactories() {
        this.factoryService.getFactories({
            page: this.page,
            size: this.size,
            search: this.searchTerm.trim() || undefined,
        }).subscribe(res => {
            this.factories = res.content;
            this.totalPages = res.totalPages;
            this.totalElements = res.totalElements;
        });
    }


    changePage(newPage: number) {
        if (newPage < 0 || newPage >= this.totalPages) return;
        this.page = newPage;
        this.loadFactories();
    }


    editFactory(factoryId: number) {
        this.router.navigate([`/factories/edit/${factoryId}`]);
    }


    deleteFactory(factoryId: number, factoryName: string): void {
        const dialogRef = this.dialog.open(ConfirmDialogComponent, {
            panelClass: 'confirm-dialog',
            data: { name: factoryName }
        });

        dialogRef.afterClosed().subscribe(result => {
            if (result) {
                this.factoryService.delete(factoryId).subscribe(() => {
                    this.factories = this.factories.filter(p => p.id !== factoryId);
                });
            }
        });
    }


    createFactory() {
        this.router.navigate(['/factories/new']);
    }


    viewDetails(id: number) {
        this.router.navigate(['/factories', id]);
    }


    applyFilters() {
        this.page = 0;
        this.loadFactories();
    }

    onSearchChange(event: Event) {
        const value = (event.target as HTMLInputElement).value;
        this.searchSubject.next(value);
    }

}
