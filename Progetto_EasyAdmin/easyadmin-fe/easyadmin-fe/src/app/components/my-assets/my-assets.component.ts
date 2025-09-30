import { Component, Input, OnInit } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { CommonModule } from '@angular/common';
import { TextareaModule } from 'primeng/textarea';
import { FormsModule } from '@angular/forms';
import { MessageModule } from 'primeng/message';

import { ToastModule } from 'primeng/toast';
import { FloatLabelModule } from 'primeng/floatlabel';
import { MyAsset } from '../../model/asset/my-asset.model';
import { AssetService } from '../../services/asset.service';
import { AssetCardComponent } from '../asset-card/asset-card.component';
import { TicketService } from '../../services/ticket.service';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';

@Component({
  selector: 'app-my-assets',
  standalone: true,
  templateUrl: './my-assets.component.html',
  styleUrl: './my-assets.component.css',
  imports: [AssetCardComponent, ButtonModule, DialogModule, CommonModule, InputTextModule, MessageModule, FormsModule, TextareaModule, FloatLabelModule, ToastModule],
  providers: [MessageService]
})
export class MyAssetsComponent implements OnInit {
  assets: MyAsset[] = [];
  noAssets: boolean = true;
  selectedAssetId: number = 0;
  newTicket: any = [];

  displayOpenTicketDialog: boolean = false;
  ticketDescription: string = '';
  ticketName: string = '';
  ticket: any = null;
  userRole: string = '';
  errorMessageTicket: string = '';
  loadingModal: boolean = false;

  @Input() userId!: number;


  constructor(private assetService: AssetService, private ticketService: TicketService, private router: Router, private messageService: MessageService) { }

  ngOnInit(): void {
    this.loadAssets();
  }

  navigateTo(path: string) {
    this.router.navigate([path]);
  }

  loadAssets(): void {
    this.assetService.getMyAssets(0, 10000, this.userId).subscribe({
      next: (data) => {
        this.noAssets = false;
        this.assets = data.content;
      },
      error: (err) => {
        this.assets = []
      },
    });
  }

  openTicket(assetId: number): void {
    if (!assetId) {
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Nessun Asset selezionato' });
      return;
    }
    this.selectedAssetId = assetId;
    this.ticketDescription = '';
    this.ticketName = '';
    this.displayOpenTicketDialog = true;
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
    if (this.selectedAssetId === 0) {
      this.errorMessageTicket = "Nessun Asset selezionato"
    }

    this.ticket = {
      "name": this.ticketName,
      "description": this.ticketDescription,
      "status": "APERTO",
      "openDate": new Date().toISOString(),
      "fkIdUser": this.userId,
      "fkIdAsset": this.selectedAssetId
    }

    this.loadingModal = true;
    this.ticketService.createTicket(this.ticket).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Ticket Aperto', detail: 'Il ticket è stato creato con successo' });
        setTimeout(() => {
          this.loadingModal = false;
          this.displayOpenTicketDialog = false;
          this.navigateTo("../ticket")
        }, 1500)

      },
      error: (err) => {
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: "Errore durante l'apertura del ticket" });

      }
    })
  }

  closeTicketModal() {

  }

}
