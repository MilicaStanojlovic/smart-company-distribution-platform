import { Component } from '@angular/core';
import {ManagerListItem} from "../manager.model";
import {ManagerService} from "../manager.service";
import {Subject} from "rxjs";
import {debounceTime} from "rxjs/operators";

@Component({
    selector: 'app-managers-overview',
    standalone: false,
    templateUrl: './managers-overview.component.html',
    styleUrl: './managers-overview.component.css'
})
export class ManagersOverviewComponent {
    isRegisterModalOpen = false;

    managers: ManagerListItem[] = [];
    searchQuery = '';
    page = 0;

    private searchSubject = new Subject<string>();

    constructor(private managerService: ManagerService) {
        this.searchSubject.pipe(debounceTime(400)).subscribe(query => {
            this.page = 0;
            this.loadManagers(query);
        });
    }

    ngOnInit() {
        this.loadManagers();
    }


    onSearchChangeDebounced() {
        this.searchSubject.next(this.searchQuery);
    }

    loadManagers(query: string = this.searchQuery) {
        this.managerService.search(query, this.page).subscribe(res => {
            this.managers = res.content;
        });
    }


    toggleBlock(manager: ManagerListItem) {
        if(manager.status === 'BLOCKED') {
            this.managerService.unblock(manager.id).subscribe(() => this.loadManagers());
        } else {
            this.managerService.block(manager.id).subscribe(() => this.loadManagers());
        }
    }


    openRegisterModal() {
        this.isRegisterModalOpen = true;
    }

    closeRegisterModal(refresh = false) {
        this.isRegisterModalOpen = false;

        if (refresh) {
            this.loadManagers();
        }
    }

}
