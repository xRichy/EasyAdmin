import { CommonModule } from '@angular/common';
import { Component, EventEmitter, inject, OnInit, Output, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { AvatarModule } from 'primeng/avatar';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PaginatorModule } from 'primeng/paginator';
import { PopoverModule } from 'primeng/popover';
import { SelectModule } from 'primeng/select';
import { Table, TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';
import { BadgeModule } from 'primeng/badge';
import { OverlayBadgeModule } from 'primeng/overlaybadge';
import { SkeletonModule } from 'primeng/skeleton';
import { TableRowCollapseEvent, TableRowExpandEvent } from 'primeng/table';
import { ChipModule } from 'primeng/chip';
import { Ticket } from '../../model/ticket/ticket.model';
import { TicketService } from '../../services/ticket.service';
import { BasicUser } from '../../model/user/user-basic-info.model';
import { Asset } from '../../model/asset/asset.model';
import { AssetService } from '../../services/asset.service';
import { UserService } from '../../services/user.service';
import { TicketHistory } from '../../model/ticket-history/ticket-history.model';
import { TicketHistoryService } from '../../services/ticket-history.service';
import { NotificationGlobalService } from '../../services/notification-global.service';
import { Subscription } from 'rxjs';
import { NotificationService } from '../../services/notification.service';
import { TicketHistoryResponse } from '../../model/ticket-history/ticket-history-response.model';

@Component({
  selector: 'app-ticket-table',
  imports: [CommonModule, TableModule, TagModule, DialogModule,
    FormsModule, ButtonModule, InputTextModule, MessageModule,
    ToastModule, AvatarModule, AvatarGroupModule,
    SelectModule, DatePickerModule, PaginatorModule, PopoverModule,
    TooltipModule, BadgeModule, OverlayBadgeModule, SkeletonModule, ChipModule],
  templateUrl: './ticket-table.component.html',
  styleUrl: './ticket-table.component.css',
  providers: [MessageService]
})
export class TicketTableComponent implements OnInit {

  private notificationGlobalService = inject(NotificationGlobalService);
  private notificationService = inject(NotificationService);

  userRole: string = '';
  userId: number = 0;

  tickets: any[] = [];
  maxTicketsPerPage: number = 10;
  totalRecords: number = 0;
  loading: boolean = true;
  loadingModal: boolean = false;

  displayEditDialog: boolean = false;
  displayDeleteDialog: boolean = false;
  displayCreateDialog: boolean = false;
  displayOpenTicketDialog: boolean = false;
  displayFilterDialog: boolean = false;

  @ViewChild('dt') dt!: Table;


  ticketDescription: string = '';
  selectedTicket: any = [];
  newTicket: any = this.resetTicket();

  ticketHistories: { [ticketId: number]: TicketHistoryResponse[] } = {};
  loadingTicketHistory: { [ticketId: number]: boolean } = {};
  expandedRows: { [s: string]: boolean } = {};

  errorMessage: string = '';

  filteredRoles: any[] = [];

  first: number = 0;

  notificationForTicketId: number[] = []
  private notificationSubscription: Subscription | null = null;

  private allNotificationSubscription: Subscription | null = null;
  mapNotification: Map<number, number> = new Map();

  @Output() openTicketSection = new EventEmitter<Ticket>();

  statuses = [
    { label: 'Aperto', value: 'APERTO' },
    { label: 'In lavorazione', value: 'IN_LAVORAZIONE' },
    { label: 'Rifiutato', value: 'RIFIUTATO' },
    { label: 'Risolto', value: 'RISOLTO' }
  ];

  allUsers: any = []
  allAssets: any = []

  filters = [
    { label: 'name', value: null, op: "text", placeholder: "Nome" },
    { label: 'status', value: null, op: "select", placeholder: "Stato" },
    { label: 'description', value: null, op: "textarea", placeholder: "Descrizione" },
    { label: 'openDate', value: null, op: "date", placeholder: "Data apertura" },
    { label: 'closeDate', value: null, op: "date", placeholder: "Data chiusura" },
    { label: 'fkIdUser', value: null, op: "text", placeholder: "Utente" },
    { label: 'fkIdAsset', value: null, op: "text", placeholder: "Asset" },
  ]

  fields = [
    { label: 'name', value: null, op: "text", placeholder: "Nome", filterdBy: null, options: [] },
    { label: 'status', value: null, op: "select", placeholder: "Stato", filterdBy: null, options: [] },
    { label: 'description', value: null, op: "textarea", placeholder: "Descrizione", filterdBy: null, options: [] },
    { label: 'openDate', value: null, op: "date", placeholder: "Data apertura", filterdBy: null, options: [] },
    { label: 'closeDate', value: null, op: "date", placeholder: "Data chiusura", filterdBy: null, options: [] },
    { label: 'fkIdUser', value: null, op: "select_filtered", placeholder: "Utente", filterdBy: null, options: [] },
    { label: 'fkIdAsset', value: null, op: "select_filtered", placeholder: "Asset", filterdBy: null, options: [] },
  ]

  constructor(private ticketService: TicketService, private ticketHistoryService: TicketHistoryService, private messageService: MessageService, private assetService: AssetService, private userService: UserService) { }

  ngOnInit(): void {
    this.getUserRoleAndId()
    this.getAllUsersAndAssets()
    this.loadTickets(0, this.maxTicketsPerPage)
    this.updatePaginatorFirst();

    this.notificationGlobalService.getUnreadTicketIds$().subscribe(ticketsIds => {
      this.notificationForTicketId = ticketsIds
    })

    this.notificationSubscription = this.notificationGlobalService.newGlobalNotifications$.subscribe(notification => {
      this.notificationForTicketId.push(notification.ticketId)
      console.log(this.notificationForTicketId)
    });

    this.allNotificationSubscription = this.notificationGlobalService.allNotifications$.subscribe(notifications => {
      this.mapNotification.clear();
      notifications.forEach(notification => {

        if (!this.mapNotification.has(notification.ticketId)) {
          this.mapNotification.set(notification.ticketId, 1);
        } else {
          this.mapNotification.set(notification.ticketId, (this.mapNotification.get(notification.ticketId) || 0) + 1);
        }

      })
    })

  }

  ngOnDestroy(): void {
    this.notificationSubscription?.unsubscribe();
  }

  onPageChange(event: any) {
    this.first = event.first; // Aggiorna l'indice del primo elemento
    this.maxTicketsPerPage = event.rows; // Aggiorna righe per pagina se necessario
    this.loadTickets(event.page, event.rows); // event.page è l'indice pagina base 0
  }

  loadTickets(page: number, pageSize: number) {
    this.loading = true;

    const filterObj: any = {};
    if (this.userRole === 'admin') {
      this.filters.forEach(filter => {
        if (filter.value) {

          if (filter.op === "date") {
            console.log(filter.value)
            console.log(new Date(filter.value).toISOString().split("T")[0])
            const date = new Date(filter.value)
            date.setDate(date.getDate() + 1)
            filterObj[filter.label] = date.toISOString().split("T")[0]
          } else {
            filterObj[filter.label] = filter.value;
          }
        }
      })
    } else {
      filterObj["fkIdUser"] = this.userId;
    }

    this.ticketService.searchTickets(page, pageSize, filterObj).subscribe({
      next: (response) => {
        this.tickets = response.content;
        this.totalRecords = response.page.totalElements;
        this.loading = false;
      },
      error: (err) => {
        this.tickets = [];
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore durante il caricamento dei tickets: ' + err.error.message });
      }
    })

  }

  editTicket(ticket: any) {

    this.selectedTicket = {
      ...ticket,
      openDate: this.formatDateForDatepicker(ticket.openDate),
      closeDate: this.formatDateForDatepicker(ticket.closeDate)
    };
    this.displayEditDialog = true;
  }

  deleteTicket(ticket: any) {
    this.selectedTicket = ticket;
    this.displayDeleteDialog = true;
  }

  openTicket(ticket: any) {
    this.openTicketSection.emit(ticket);

  }

  createTicket() {
    this.loadingModal = true;

    this.fields.forEach(field => {
      if (field.op === "date" && field.value) {
        (this.newTicket as any)[field.label] = this.setDateToNoon(field.value);
      } else {
        (this.newTicket as any)[field.label] = field.value;
      }
    });

    this.ticketService.createTicket(this.newTicket).subscribe({
      next: (res) => {
        this.newTicket = this.resetTicket();
        this.displayCreateDialog = false;
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Ticket creato con successo' });
        this.loadTickets(0, this.maxTicketsPerPage);
      },
      error: (err) => {
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nella creazione del ticket: ' + err.error.message });
        this.loadingModal = false;
      },
      complete: () => {
        this.loadingModal = false;
      }
    });
  }


  updateTicket() {
    this.loadingModal = true;

    if ((this.selectedTicket.status.toLocaleLowerCase() === 'risolto' || this.selectedTicket.status.toLocaleLowerCase() === 'rifiutato') && !this.selectedTicket.closeDate) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Inserisci la Data di Chiusura del Ticket per chiudere un Ticket' });
      this.loadingModal = false;
      return;
    }

    if (this.selectedTicket.openDate) {
      this.selectedTicket.openDate = this.setDateToNoon(this.selectedTicket.openDate);
    }
    if (this.selectedTicket.closeDate) {
      this.selectedTicket.closeDate = this.setDateToNoon(this.selectedTicket.closeDate);
    }


    this.ticketService.updateTicket(this.selectedTicket).subscribe({
      next: () => {
        this.selectedTicket = this.resetTicket();
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Ticket aggiornato con successo' });
        this.displayEditDialog = false;
        this.loadTickets(0, this.maxTicketsPerPage);
      },
      error: () => {
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nell’aggiornamento del ticket' });
        this.loadingModal = false;
      },
      complete: () => {
        this.loadingModal = false;
      }
    });
  }


  confirmDelete() {
    this.loadingModal = true;
    this.ticketService.deleteTicket(this.selectedTicket.id).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Eliminato', detail: 'Asset eliminato con successo' });
        this.displayDeleteDialog = false;
        this.loadTickets(0, this.maxTicketsPerPage);
      },
      error: () => {
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nell’eliminazione dell’asset' });
        this.loadingModal = false;
      }, complete: () => {
        this.loadingModal = false;
      }
    });
  }

  getAllUsersAndAssets() {
    this.userService.getAllUsers().subscribe(users => {
      this.allUsers = users;
      const userField = this.fields.find(f => f.label === 'fkIdUser');
      if (userField) {
        userField.op = 'select_filtered';
        userField.options = this.allUsers;
      }
    });

    this.assetService.getAllAssets().subscribe(assets => {
      this.allAssets = assets;

      const assetField = this.fields.find(f => f.label === 'fkIdAsset');
      if (assetField) {
        assetField.op = 'select_filtered';
        assetField.options = this.allAssets;
      }
    });
  }

  getHistoryIcon(changeType: string): string {
    switch (changeType) {
      case 'CAMBIO_STATO':
        return 'pi pi-tags';
      case 'AGGIUNTA_NOTA_ADMIN':
        return 'pi pi-user-edit';
      case 'AGGIUNTA_NOTA_DIPENDENTE':
        return 'pi pi-comment';
      default:
        console.warn(`Tipo di cambio cronologia non riconosciuto: ${changeType}`);
        return 'pi pi-info-circle';
    }
  }

  getHistoryIconColor(changeType: string): string {
    switch (changeType) {
      case 'CAMBIO_STATO':
        return 'text-blue-400';
      case 'AGGIUNTA_NOTA_ADMIN':
        return 'text-purple-400';
      case 'AGGIUNTA_NOTA_DIPENDENTE':
        return 'text-teal-400';
      default:
        return 'text-gray-400';
    }
  }

  formatHistoryChange(history: TicketHistory): string {
    switch (history.changeCode) {
      case 'CAMBIO_STATO':
        if (history.newStatus === "APERTO" && history.previousStatus === "APERTO") {
          return 'Apertura Ticket'
        }
        return 'Stato Aggiornato';
      case 'AGGIUNTA_NOTA_ADMIN':
        return 'Nota Admin';
      case 'AGGIUNTA_NOTA_DIPENDENTE':
        return 'Nota Dipendente';
      default:
        return ('Evento Sconosciuto');
    }
  }


  getSeverityTicket(status: string): any {
    switch (status) {
      case 'APERTO': return 'warn';
      case 'IN_LAVORAZIONE': return 'info';
      case 'RIFIUTATO': return 'danger';
      case 'RISOLTO': return 'success';

      case 'SUPERADMIN': return 'danger';
      case 'ADMIN': return 'help';
      case 'EMPLOYEE': return 'info';
      case 'ATTIVO': return 'help';
      case 'GUASTO': return 'warn';
      case 'DISMESSO': return 'contrast';
      case 'IN_MANUTENZIONE': return 'info';

      default: return 'secondary';
    }
  }


  filterTicket() {
    this.loadTickets(0, this.maxTicketsPerPage);
    this.displayFilterDialog = false;
  }

  resetFilters() {
    this.filters.forEach((el) => {
      el.value = null;
    })
    this.messageService.add({ severity: 'success', summary: 'Rimossi', detail: 'Rimossi tutti i filtri con successo' });
    this.loadTickets(0, this.maxTicketsPerPage);

  }

  removeFilter(label: string) {
    const filter = this.filters.find(f => f.label === label);
    if (filter) {
      filter.value = null;
    }
    this.loadTickets(0, this.maxTicketsPerPage);
  }

  loadTicketHistory(ticket: Ticket) {
    const ticketId = ticket.id;
    if (!ticketId) {
      console.error("ID del ticket non trovato per caricare la history");
      return;
    }
    this.loadingTicketHistory[ticketId] = true;
    this.ticketHistoryService.getTicketHistoryWithEmails(ticketId).subscribe({
      next: (histories) => {
        this.ticketHistories[ticketId] = histories.content;
        this.loadingTicketHistory[ticketId] = false;
      },
      error: () => {
        this.ticketHistories[ticketId] = [];
        this.loadingTicketHistory[ticketId] = false;
      }
    });
  }


  /* --------------------------------------------------------------*/


  formatDateForDatepicker(dateString: string): any {
    if (!dateString || typeof dateString === "object") return null;
    const [year, month, day] = dateString.split('-').map(Number);
    return new Date(year, month - 1, day); // Mese zero-based in JavaScript
  }

  formatDateString(dateString: string): string {
    if (!dateString) return '';
    const [year, month, day] = dateString.split('-');
    return `${day}/${month}/${year}`;
  }

  setDateToNoon(dateString: string | null): string | null {
    if (!dateString) return null;

    const date = new Date(dateString);
    date.setHours(12, 0, 0, 0); // Imposta l'orario a 12:00

    return date.toISOString(); // Restituisce la data in formato ISO con orario
  }


  resetTicket(): Ticket {
    return {
      id: 0,
      name: '',
      description: '',
      status: '',
      openDate: '',
      closeDate: undefined,
      fkIdUser: 0,
      fkIdAsset: 0
    };
  }


  getUserTooltip(user: BasicUser): string {
    return `
      Nome: ${user.name} ${user.surname}
      Email: ${user.email}
      Telefono: ${user.phone}
      Ruolo: ${user.role}
    `;
  }

  getAssetTooltip(asset: Asset): string {
    return `
      Tipo: ${asset.type}
      Marca: ${asset.brand}
      Stato: ${asset.status}
      Acquisto: ${this.formatDateString(asset.purchaseDate)}
    `;
  }

  getUserRoleAndId() {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);
        if (user.role === "SUPERADMIN" || user.role === "ADMIN") {
          this.userRole = "admin";
        } else {
          this.userRole = "employee";
        }
        if (user.idUser) {
          this.userId = user.idUser
        }
      } catch (error) {
        console.error("Errore nel parsing dei dati dell'utente:", error);
      }
    } else {
      console.warn("Nessun utente trovato in sessionStorage.");
    }
  }


  /* ============================================================================================================================== */

  hasActiveFilters(): boolean {
    return this.filters.some(f => f.value != null && f.value !== '');
  }

  getFilterDisplayValue(filter: any): string {
    if (filter.op === 'date' && filter.value instanceof Date) {
      // Formatta la data come preferisci (es. dd/mm/yyyy)
      return filter.value.toLocaleDateString('it-IT');
    }
    // Aggiungi logica per altri tipi se necessario (es. select)
    return filter.value;
  }

  private updatePaginatorFirst(): void {
    const stateKey = 'ticket-table-state';
    const storage = sessionStorage;
    const stateString = storage.getItem(stateKey);
    if (stateString) {
      try {
        const state = JSON.parse(stateString);
        this.first = state.first || 0;
        this.maxTicketsPerPage = state.rows || 10;
      } catch (e) {
        console.error("Errore parsing state tabella", e);
        this.first = 0;
      }
    } else {
      this.first = 0;
    }
  }

  get areFiltersEmpty(): boolean {
    if (!this.filters || this.filters.length === 0) {
      return true;
    }

    return this.filters.every(f => f.value == null || f.value === "");
  }

  formatStringToDDMMYYYY(dateString: string): string {
    const date = new Date(dateString);

    if (isNaN(date.getTime())) {
      return 'Invalid Date';
    }

    const day = date.getDate();
    const month = date.getMonth() + 1;
    const year = date.getFullYear();

    const paddedDay = day < 10 ? `0${day}` : day.toString();
    const paddedMonth = month < 10 ? `0${month}` : month.toString();

    return `${paddedDay}/${paddedMonth}/${year}`;
  }

  reloadTable() {
    this.dt.reset();
  }


}




