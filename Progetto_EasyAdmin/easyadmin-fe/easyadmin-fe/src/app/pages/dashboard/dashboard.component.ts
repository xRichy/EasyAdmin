import { Component } from '@angular/core';
import { AdminDashboardComponent } from '../../components/admin-dashboard/admin-dashboard.component';
import { SideBarComponent } from '../../components/side-bar/side-bar.component';
import { TicketTableComponent } from "../../components/ticket-table/ticket-table.component";

@Component({
  selector: 'app-dashboard',
  imports: [AdminDashboardComponent, SideBarComponent, TicketTableComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export default class DashboardComponent {

}
