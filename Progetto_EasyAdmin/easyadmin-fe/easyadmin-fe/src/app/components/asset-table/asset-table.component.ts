import { Component, inject, ViewChild } from '@angular/core';
import { Table, TableLazyLoadEvent, TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { DialogModule } from 'primeng/dialog';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { CommonModule } from '@angular/common';
import { MessageModule } from 'primeng/message';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { AvatarModule } from 'primeng/avatar';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { PaginatorModule } from 'primeng/paginator';
import { PopoverModule } from 'primeng/popover';

import { TooltipModule } from 'primeng/tooltip';
import { BadgeModule } from 'primeng/badge';
import { OverlayBadgeModule } from 'primeng/overlaybadge';

import { Router } from '@angular/router';
import { AssetService } from '../../services/asset.service';
import { Asset } from '../../model/asset/asset.model';
import { TicketService } from '../../services/ticket.service';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-asset-table',
  imports: [CommonModule, TableModule, TagModule, DialogModule,
    FormsModule, ButtonModule, InputTextModule, MessageModule,
    ToastModule, AvatarModule, AvatarGroupModule,
    SelectModule, DatePickerModule, PaginatorModule, PopoverModule, TooltipModule, BadgeModule, OverlayBadgeModule],
  templateUrl: './asset-table.component.html',
  styleUrl: './asset-table.component.css',
  providers: [MessageService]
})
export class AssetTableComponent {
  maxAssetsPerPage: number = 10;
  assets: any[] = [];
  totalRecords: number = 0;

  loading: boolean = true;
  loadingModal: boolean = false;

  displayEditDialog: boolean = false;
  displayDeleteDialog: boolean = false;
  displayCreateAssetDialog: boolean = false;
  displayOpenTicketDialog: boolean = false;
  displayFilterDialog: boolean = false;

  @ViewChild('dt') dt!: Table;

  ticketDescription: string = '';
  ticketName: string = '';
  ticket: any = null;
  userId: number = 0;
  userRole: string = '';

  selectedAsset: any = [];
  newAsset: Asset = this.resetAsset();

  errorMessage: string = '';
  errorMessageTicket: string = '';

  filteredRoles: any[] = [];

  allUsers: any = []

  statuses = [
    { label: 'Attivo', value: 'ATTIVO' },
    { label: 'Guasto', value: 'GUASTO' },
    { label: 'Dismesso', value: 'DISMESSO' },
    { label: 'In manutenzione', value: 'IN_MANUTENZIONE' }
  ];

  filters = [
    { label: 'name', value: null, op: "text", placeholder: "Nome" },
    { label: 'type', value: null, op: "text", placeholder: "Tipo" },
    { label: 'brand', value: null, op: "text", placeholder: "Brand" },
    { label: 'fkIdUser', value: null, op: "text", placeholder: "Utente" },
    { label: 'status', value: null, op: "select", placeholder: "Stato" },
    { label: 'purchaseDate', value: null, op: "date", placeholder: "Data acquisto" },
    { label: 'failureDate', value: null, op: "date", placeholder: "Data guasto" },
    { label: 'userAssignmentDate', value: null, op: "date", placeholder: "Data assegnazione" },
  ]

  private userService = inject(UserService);

  constructor(private assetService: AssetService, private messageService: MessageService,
    private router: Router, private ticketService: TicketService) { }

  ngOnInit(): void {
    this.getUserRoleAndId()
    this.getAllUsers()
  }

  navigateTo(path: string) {
    this.router.navigate([path]);
  }

  loadAssets(page: number, pageSize: number) {
    this.loading = true;

    const filtersObj: any = {};
    if (this.userRole === "superadmin") {
      this.filters.forEach(filter => {
        if (filter.value) {
          filtersObj[filter.label] = filter.value;
        }
      });
    } else {
      filtersObj["fkIdUser"] = this.userId;
    }

    this.assetService.getAssets(page, pageSize, filtersObj).subscribe({
      next: (response) => {
        this.assets = response.content;
        this.totalRecords = response.page.totalElements;
        this.loading = false;
      },
      error: (err) => {
        this.assets = [];
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Nessun asset trovato' });
      }
    });
  }


  onPageChange(event: any) {
    this.loadAssets(event.first / event.rows, event.rows);
  }

  getSeverityAsset(status: string): any {
    switch (status.toLocaleLowerCase()) {
      case 'attivo': return 'help';
      case 'guasto': return 'warn';
      case 'dismesso': return 'contrast';
      case 'in_manutenzione': return 'info';
    }
  }


  editAsset(asset: any) {
    this.getAllUsers()
    this.selectedAsset = {
      ...asset,
      purchaseDate: this.formatDateForDatepicker(asset.purchaseDate),
      failureDate: this.formatDateForDatepicker(asset.failureDate),
      userAssignmentDate: this.formatDateForDatepicker(asset.userAssignmentDate)
    };
    this.displayEditDialog = true;
  }

  deleteAsset(asset: any) {
    this.selectedAsset = asset;
    this.displayDeleteDialog = true;
  }

  openTicket(asset: any) {
    this.selectedAsset = asset;
    this.displayOpenTicketDialog = true;
  }


  createAsset() {
    this.loadingModal = true;
    this.formateDate(this.newAsset)

    if (!this.checkAssetProperties(this.selectedAsset)) {
      this.loadingModal = false;
      return;
    }

    this.assetService.createAsset(this.newAsset).subscribe({
      next: (res) => {
        this.reloadTable()
        this.loadingModal = false;
        this.newAsset = this.resetAsset();
        this.displayCreateAssetDialog = false;
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Asset creato con successo' });
        //this.loadAssets(0, this.maxAssetsPerPage);
      },
      error: (err) => {
        console.log(err.error);
        this.loadingModal = false;
        this.errorMessage = 'Errore creazione asset'
      }
    });
  }


  updateAsset() {
    this.loadingModal = true;


    if (!this.checkAssetProperties(this.selectedAsset)) {
      this.loadingModal = false;
      console.log(this.selectedAsset)
      return;
    }

    this.formateDate(this.selectedAsset);

    this.assetService.updateAsset(this.selectedAsset).subscribe({
      next: () => {
        this.reloadTable()
        this.loadingModal = false;
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Asset modificato con successo' });
        this.displayEditDialog = false;
        //this.loadAssets(0, this.maxAssetsPerPage);
      },
      error: () => {
        this.loadingModal = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nella modifica dell’asset' });
      }
    });
  }

  confirmDelete() {
    this.loadingModal = true;
    this.assetService.deleteAsset(this.selectedAsset.id).subscribe({
      next: () => {
        this.reloadTable()
        this.loadingModal = false;
        this.messageService.add({ severity: 'success', summary: 'Eliminato', detail: 'Asset eliminato con successo' });
        this.displayDeleteDialog = false;
        //this.loadAssets(0, this.maxAssetsPerPage);
      },
      error: () => {
        this.loadingModal = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nell’eliminazione dell’asset' });
      }
    });
  }

  submitTicket() {
    if (this.ticketName === '') {
      this.errorMessageTicket = "Inserisci un Nome per il Ticket"
      return;
    }
    if (this.ticketDescription === '') {
      this.errorMessageTicket = "Inserisci una Descrizione per il Ticket"
      return;
    }
    this.ticket = {
      "name": this.ticketName,
      "description": this.ticketDescription,
      "status": "APERTO",
      "openDate": new Date().toISOString(),
      "fkIdUser": this.userId,
      "fkIdAsset": this.selectedAsset.id
    }

    this.loadingModal = true;
    this.ticketService.createTicket(this.ticket).subscribe({
      next: () => {
        this.loadingModal = false;
        this.messageService.add({ severity: 'success', summary: 'Ticket Aperto', detail: 'Il ticket è stato creato con successo' });
        setTimeout(() => {
          this.displayOpenTicketDialog = false;
          this.navigateTo("../ticket")
        }, 1000)

      },
      error: (err) => {
        this.loadingModal = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Errore durante l'apertura del ticket" });

      }
    })

  }

  closeOpenTicket() {
    this.displayOpenTicketDialog = false;
    this.ticketDescription = '';
  }

  filterAsset() {
    this.reloadTable()
    //this.loadAssets(0, this.maxAssetsPerPage);
    this.displayFilterDialog = false;
  }

  resetFilters() {
    this.filters.forEach((el) => {
      el.value = null;
    })
    this.messageService.add({ severity: 'success', summary: 'Rimossi', detail: 'Rimossi tutti i filtri con successo' });
    this.reloadTable()
    //this.loadAssets(0, this.maxAssetsPerPage);

  }

  removeFilter(label: string) {
    const filter = this.filters.find(f => f.label === label);
    if (filter) {
      filter.value = null;
    }
    this.reloadTable()
    //this.loadAssets(0, this.maxAssetsPerPage);
  }


  // Metodo per resettare l'oggetto Asset
  resetAsset(): Asset {
    return {
      id: 0,
      name: '',
      type: '',
      brand: '',
      status: 'attivo',
      purchaseDate: '',
      failureDate: undefined,
      userAssignmentDate: undefined,
      fkIdUser: undefined
    };
  }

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

  setDateToNoon(dateString: string | undefined): string | undefined {
    if (!dateString) return undefined;

    const date = new Date(dateString);
    date.setHours(12, 0, 0, 0); // Imposta l'orario a 12:00

    return date.toISOString(); // Restituisce la data in formato ISO con orario
  }

  getUserRoleAndId() {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);

        this.userRole = user.role.toLowerCase();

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

  formateDate(asset: any) {
    if (asset.failureDate !== undefined && asset.failureDate !== null) {
      asset.failureDate = this.setDateToNoon(asset.failureDate);
    }
    asset.purchaseDate = this.setDateToNoon(asset.purchaseDate) || asset.purchaseDate;
    asset.userAssignmentDate = this.setDateToNoon(asset.userAssignmentDate) || asset.userAssignmentDate;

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

  getAllUsers() {
    this.userService.getAllUsers().subscribe(users => {
      this.allUsers = users;

    });
  }

  checkAssetProperties(asset: Asset) {
    if (asset.fkIdUser && !asset.userAssignmentDate) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Inserire una data assegnazione" });
      return false;
    }
    if (asset.userAssignmentDate && !asset.fkIdUser) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Inserire un utente a cui assegnare l'asset" });
      return false;
    }
    if ((asset.status === "GUASTO" || asset.status === "IN_MANUTENZIONE") && !asset.failureDate) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Inserire data del guasto" });
      return false;
    }
    if (asset.failureDate && !(asset.status === "GUASTO" || asset.status === "IN_MANUTENZIONE")) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Selezionare lo stato Guasto" });
      return false;
    }
    if (asset.fkIdUser && !(asset.purchaseDate < asset.userAssignmentDate!)) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: "La data di acquisto deve precedere la data di assegnamento" });
      return false;
    }

    return true;
  }

  reloadTable() {
    this.dt.reset();
  }

  loadUsersLazy(event: TableLazyLoadEvent) {
    let rows = event.rows ?? 1
    if (event.rows === 0)
      rows = 10
    this.loadAssets((event.first ?? 0) / rows, 10);
  }


}
