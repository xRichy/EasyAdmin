import { Component, OnInit, AfterViewInit } from '@angular/core';
import { UserService } from '../../services/user.service';
import { AssetService } from '../../services/asset.service';
import { TicketService } from '../../services/ticket.service';
import Chart from 'chart.js/auto';
import { TicketResponse } from '../../model/ticket/ticket-response.model';
import { AssetStatusCountResponse } from '../../model/asset/asset-status-count-response.model';
import { TicketHistoryService } from '../../services/ticket-history.service';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit, AfterViewInit {

  totalUsers = 0;
  totalAssets = 0;
  openTickets = 0;
  assetsStatus: AssetStatusCountResponse[] = [];

  constructor(
    private userService: UserService,
    private assetService: AssetService,
    private ticketService: TicketService,
    private ticketHistoryService: TicketHistoryService
  ) { }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  ngAfterViewInit(): void {
    // render charts after view is ready 
  }

  loadDashboardData(): void {
    this.userService.countUsers().subscribe(res => this.totalUsers = res);

    this.assetService.countAssets().subscribe(res => this.totalAssets = res);

    this.assetService.getAssetStatusCounts().subscribe(res => {
      this.assetsStatus = res;
      console.log(res);
      const formattedForChart = res.map(item => ({
        ...item,
        status: this.formatString(item.status)
      }));
      this.renderAssetChart(formattedForChart);
    });

    this.ticketService.countActiveTickets().subscribe(res => {
      this.openTickets = res;
      console.log(res);
    });

    this.renderTicketChartFromService();
  }

  renderAssetChart(statusCounts: AssetStatusCountResponse[]): void {
    const ctx = document.getElementById('assetChart') as HTMLCanvasElement;

    new Chart(ctx, {
      type: 'doughnut',
      data: {
        labels: statusCounts.map(item => item.status),
        datasets: [{
          data: statusCounts.map(item => item.count),
          backgroundColor: ['#3b82f6', '#10b981', '#f59e0b', '#ef4444'],
          borderWidth: 0,
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: {
            labels: {
              color: '#fff'
            }
          }
        }
      }
    });
  }

  renderTicketChartFromService(): void {
    this.ticketHistoryService.countStatesPerMonth().subscribe(response => {
      const openData: number[] = [];
      const inProgressData: number[] = [];
      const resolvedData: number[] = [];
      const rejectedData: number[] = [];

      const italianMonths = ['Gen', 'Feb', 'Mar', 'Apr', 'Mag', 'Giu', 'Lug', 'Ago', 'Set', 'Ott', 'Nov', 'Dic'];

      response.tickets.forEach(item => {
        openData.push(item.states.find(s => s.status === 'APERTO')?.count || 0);
        inProgressData.push(item.states.find(s => s.status === 'IN_LAVORAZIONE')?.count || 0);
        resolvedData.push(item.states.find(s => s.status === 'RISOLTO')?.count || 0);
        rejectedData.push(item.states.find(s => s.status === 'RIFIUTATO')?.count || 0);
      });

      const ctx = document.getElementById('ticketChart') as HTMLCanvasElement;
      new Chart(ctx, {
        type: 'bar',
        data: {
          labels: italianMonths,
          datasets: [
            {
              label: 'Aperti',
              backgroundColor: '#F29C09',
              data: openData,
            },
            {
              label: 'In Lavorazione',
              backgroundColor: '#3b82f6',
              data: inProgressData,
            },
            {
              label: 'Chiusi',
              backgroundColor: '#10b981',
              data: resolvedData,
            },
            {
              label: 'Rifiutati',
              backgroundColor: '#FF1515',
              data: rejectedData,
            }
          ]
        },
        options: {
          responsive: true,
          plugins: {
            legend: {
              labels: {
                color: '#fff'
              }
            }
          },
          scales: {
            x: {
              ticks: {
                color: '#fff'
              },
              grid: {
                color: 'rgba(255, 255, 255, 0.1)'
              }
            },
            y: {
              ticks: {
                color: '#fff'
              },
              grid: {
                color: 'rgba(255, 255, 255, 0.1)'
              }
            }
          }
        }
      });
    });
  }



  renderTicketChart(tickets: TicketResponse[]): void {
    const ctx = document.getElementById('ticketChart') as HTMLCanvasElement;
    const monthlyStats = Array(12).fill(0).map(() => ({ open: 0, closed: 0, processing: 0, rejected: 0 }));

    tickets.forEach(t => {
      const date = new Date(t.ticket.openDate);
      const monthIndex = date.getMonth();
      if (t.ticket.status === 'APERTO') {
        monthlyStats[monthIndex].open += 1;
      } else if (t.ticket.status === 'RISOLTO') {
        monthlyStats[monthIndex].closed += 1;
      } else if (t.ticket.status === 'IN_LAVORAZIONE') {
        monthlyStats[monthIndex].processing += 1;
      } else if (t.ticket.status === 'RIFIUTATO') {
        monthlyStats[monthIndex].rejected += 1;
      }
    });

    new Chart(ctx, {
      type: 'bar',
      data: {
        labels: ['Gen', 'Feb', 'Mar', 'Apr', 'Mag', 'Giu', 'Lug', 'Ago', 'Set', 'Ott', 'Nov', 'Dic'],
        datasets: [
          {
            label: 'Aperti',
            backgroundColor: '#F29C09',
            data: monthlyStats.map(m => m.open),
          }, {
            label: 'In Lavorazione',
            backgroundColor: '#3b82f6',
            data: monthlyStats.map(m => m.processing),
          }, {
            label: 'Chiusi',
            backgroundColor: '#10b981',
            data: monthlyStats.map(m => m.closed),
          }, {
            label: 'Rifiutati',
            backgroundColor: '#FF1515',
            data: monthlyStats.map(m => m.rejected),
          }
        ]
      },
      options: {
        responsive: true,
        plugins: {
          legend: {
            labels: {
              color: '#fff'
            }
          }
        },
        scales: {
          x: {
            ticks: {
              color: '#fff'
            },
            grid: {
              color: 'rgba(255, 255, 255, 0.1)'
            }
          },
          y: {
            ticks: {
              color: '#fff'
            },
            grid: {
              color: 'rgba(255, 255, 255, 0.1)'
            }
          }
        }
      }
    });
  }

  formatString(input: string): string {
    if (!input) return '';
    const formatted = input.replace(/_/g, ' ').toLowerCase();
    return formatted.charAt(0).toUpperCase() + formatted.slice(1);
  }


}
