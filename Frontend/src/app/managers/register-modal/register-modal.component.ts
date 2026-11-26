import {Component, EventEmitter, Output} from '@angular/core';

@Component({
    selector: 'app-register-modal',
    standalone: false,
    templateUrl: './register-modal.component.html',
    styleUrl: './register-modal.component.css'
})
export class RegisterModalComponent {
    @Output() close = new EventEmitter<boolean>();

    onClose() {
        this.close.emit(true);
    }

    protected readonly alert = alert;
}
