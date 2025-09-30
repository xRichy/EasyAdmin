import { Component, ViewChild } from '@angular/core';
import { SideBarComponent } from '../../components/side-bar/side-bar.component';
import { TicketTableComponent } from "../../components/ticket-table/ticket-table.component";
import { TicketChatComponent } from '../../components/ticket-chat/ticket-chat.component';
import { Ticket } from '../../model/ticket/ticket.model';

@Component({
  selector: 'app-ticket-page',
  imports: [SideBarComponent, TicketTableComponent, TicketChatComponent],
  templateUrl: './ticket-page.component.html',
  styleUrl: './ticket-page.component.css'
})
export default class TicketPageComponent {
  isTicketSelected: boolean = false;
  selectedTicket: Ticket | null = null;
  @ViewChild("TicketTableComponent") ticketTableComponent!: TicketTableComponent;

  toggleTicketSelected(ticket: Ticket | null) {
    this.selectedTicket = ticket;
    this.isTicketSelected = !!ticket;
    if (ticket === null) {
      this.ticketTableComponent.reloadTable();
    }
  }
}
