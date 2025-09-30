import { Injectable } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class UtilsService {

    constructor() { }

    getSeverity(status: string): any {
        const normalized = status.toLocaleLowerCase();

        switch (normalized) {
            case 'aperto': return 'warn';
            case 'in_lavorazione': return 'info';
            case 'risolto': return 'success';
            case 'rifiutato': return 'danger';

            case 'superadmin': return 'danger';
            case 'admin': return 'help';
            case 'employee': return 'info';

            case 'attivo': return 'help';
            case 'guasto': return 'warn';
            case 'dismesso': return 'contrast';
            case 'in_manutenzione': return 'info';

            default: return 'success';
        }
    }
}
