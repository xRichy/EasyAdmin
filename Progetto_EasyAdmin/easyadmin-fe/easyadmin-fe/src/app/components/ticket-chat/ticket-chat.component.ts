import { Component, Input, Output, EventEmitter, ViewChild, AfterViewInit, OnInit, OnDestroy, inject, ChangeDetectorRef } from '@angular/core';
import { Ticket } from '../../model/ticket/ticket.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PanelModule } from 'primeng/panel';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { ScrollPanel } from 'primeng/scrollpanel';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { TagModule } from 'primeng/tag';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { MessageService, ConfirmationService } from 'primeng/api';
import { TicketHistoryService } from '../../services/ticket-history.service';
import { AddNoteTicketHistory } from '../../model/ticket-history/add-note-ticket-history.model';
import { TicketHistoryMessage } from '../../model/ticket-history/ticket-history-message.model';
import { TicketService } from '../../services/ticket.service';
import { WebsocketService } from '../../services/websocket.service';
import { Subscription, Observable, of } from 'rxjs';
import { map, catchError, take } from 'rxjs/operators';
import { TicketHistory } from '../../model/ticket-history/ticket-history.model';
import { NotificationGlobalService } from '../../services/notification-global.service';
import { UserService } from '../../services/user.service';


interface Message {
  id: number,
  idUser: number,
  sender: string;
  content: string;
  timestamp: any;
  email: string;
}

@Component({
  selector: 'app-ticket-chat',
  standalone: true,
  templateUrl: './ticket-chat.component.html',
  styleUrls: ['./ticket-chat.component.css'],
  imports: [CommonModule, FormsModule, PanelModule, ButtonModule, InputTextModule, ScrollPanelModule, TagModule, ConfirmDialogModule, ToastModule, ProgressSpinnerModule],
  providers: [MessageService, ConfirmationService]
})
export class TicketChatComponent implements OnInit, AfterViewInit, OnDestroy {
  @Input() ticket: Ticket | null = null;
  @Output() backToTable = new EventEmitter<void>();
  @ViewChild('scrollPanel') scrollPanel!: ScrollPanel;

  messages: Message[] = [];
  messagesAdmin: TicketHistoryMessage[] = [];
  messagesEmployee: TicketHistoryMessage[] = []
  newMessage: string = '';
  showDetails: boolean = false;
  userRole: string = '';
  userId: number = 0;
  email: string = '';
  newState: string = '';

  isLoadingHistory = false; // Stato per indicatore caricamento cronologia
  isSending = false;      // Stato per disabilitare input/bottone durante invio

  private ticketHistoryService = inject(TicketHistoryService);
  private ticketService = inject(TicketService);
  private confirmationService = inject(ConfirmationService);
  private messageService = inject(MessageService);
  private webSocketService = inject(WebsocketService);
  private cdRef = inject(ChangeDetectorRef); // Per forzare aggiornamenti UI se necessario
  private notificationGlobalService = inject(NotificationGlobalService);
  private userService = inject(UserService);


  private notificationSubscription: Subscription | null = null;
  private wsSubscription: Subscription | null = null;
  private historySubscription: Subscription | null = null;
  private addNoteSubscription: Subscription | null = null;

  ngOnInit(): void {
    this.getUserRoleAndId();
    if (this.ticket && this.ticket.id) {
      console.log(`Inizializzazione chat per Ticket ID: ${this.ticket.id}, Stato: ${this.ticket.status}`);
      this.loadMessages();
      this.connectWebSocket();
    } else {
      console.error("Ticket non valido o mancante in ngOnInit.");
      this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Dati del ticket non disponibili.' });
    }
  }
  ngAfterViewInit() {

  }

  ngOnDestroy(): void {
    console.log("Distruzione componente TicketChat, disconnessione WebSocket e unsubscribe.");
    this.wsSubscription?.unsubscribe();
    this.historySubscription?.unsubscribe();
    this.addNoteSubscription?.unsubscribe();
    if (this.ticket && this.ticket.id) {
      this.webSocketService.disconnectTicketChannel(this.ticket.id);
    }
  }

  connectWebSocket(): void {
    if (!this.ticket || !this.ticket.id) return;

    this.webSocketService.subscribeToTicket(this.ticket.id);

    this.wsSubscription = this.webSocketService.newMessages$.subscribe(
      (historyEntry: TicketHistory) => {
        console.log('Nuovo messaggio TicketHistory ricevuto via WS:', historyEntry);

        if (historyEntry.fkIdTicket === this.ticket!.id &&
          historyEntry.note &&
          (historyEntry.changeCode === 'AGGIUNTA_NOTA_ADMIN' || historyEntry.changeCode === 'AGGIUNTA_NOTA_DIPENDENTE')) {
          if (!this.messages.some(m => m.id === historyEntry.id)) {
            console.log('Elaborazione nuovo messaggio WS univoco ID:', historyEntry.id);

            this.mapTicketHistoryToMessage(historyEntry).subscribe({
              next: (newMessage: Message) => {
                console.log('Aggiunta nuovo messaggio mappato (post fetch utente):', newMessage);
                this.messages.push(newMessage);

                if (newMessage.idUser !== this.userId) {
                  this.notificationGlobalService.markAllNotificationOfTicketAsRead(historyEntry.fkIdTicket);
                  console.log(`Notifiche per il ticket ${historyEntry.fkIdTicket} segnate come lette (messaggio da altro utente ID: ${newMessage.idUser}).`);
                } else {
                  console.log(`Notifiche per il ticket ${historyEntry.fkIdTicket} NON segnate come lette (messaggio dall'utente corrente ID: ${newMessage.idUser}).`);
                }

                this.scrollToBottom();
                this.cdRef.detectChanges();
              },
              error: (err) => {
                console.error("Errore critico nello stream di mapTicketHistoryToMessage non intercettato internamente:", err);
              }
            });
          } else {
            console.warn(`Messaggio duplicato ricevuto via WS (ID: ${historyEntry.id}), scartato.`);
          }
        } else {
          console.log('Messaggio WS scartato (non è una nota o per un altro ticket). ChangeCode:', historyEntry.changeCode);
        }
      },
      (error) => {
        console.error("Errore nella sottoscrizione ai messaggi WebSocket:", error);
      }
    );



    this.notificationSubscription = this.notificationGlobalService.newGlobalNotifications$.subscribe(notification => {
      if (notification.note === null) {
        this.newState = notification.changeCode
        this.ticket!.status = notification.changeCode
      }

    });
  }

  loadMessages() {
    if (!this.ticket || !this.ticket.id) return;

    if (this.ticket.status !== "IN_LAVORAZIONE" && this.ticket.status !== "RISOLTO") {
      console.log(`Chat non visualizzata per lo stato ticket: ${this.ticket.status}`);
      this.messages = [];
      return;
    }
    this.isLoadingHistory = true;

    this.ticketHistoryService.getChat(this.ticket!.id).subscribe({
      next: (response) => {
        console.log('Risposta cronologia chat ricevuta:', response);
        const messagesAdmin: Message[] = response.admin?.content.map(msg => ({
          id: msg.id,
          idUser: msg.idUser,
          sender: 'admin',
          content: msg.note,
          timestamp: new Date(msg.modifiedAt),
          email: msg.email
        })) || [];

        const messagesEmployee: Message[] = response.employee?.content.map(msg => ({
          id: msg.id,
          idUser: msg.idUser,
          sender: 'employee',
          content: msg.note,
          timestamp: new Date(msg.modifiedAt),
          email: msg.email
        })) || [];

        // Merge e ordinamento cronologico
        this.messages = [...messagesAdmin, ...messagesEmployee].sort(
          (a, b) => a.timestamp.getTime() - b.timestamp.getTime()
        );

        this.messages.map((message) => {
          message.timestamp = this.formatDate(message.timestamp);
        })

        console.log('Cronologia messaggi mappata e ordinata:', this.messages);
        this.isLoadingHistory = false;
        this.scrollToBottom();
        this.cdRef.detectChanges();


        this.notificationGlobalService.markAllNotificationOfTicketAsRead(this.ticket!.id);

      },
      error: (err) => {
        console.error("Errore nel caricamento della cronologia chat:", err);
        this.messageService.add({ severity: 'error', summary: 'Errore Caricamento', detail: 'Impossibile caricare i messaggi precedenti.' });
        this.isLoadingHistory = false;
      }
    });
  }

  sendMessage() {
    if (!this.ticket || !this.ticket.id) {
      console.error("Impossibile inviare il messaggio: ticket non valido.");
      return;
    }
    const messageContent = this.newMessage.trim();

    if (messageContent && !this.isSending) {
      console.log(`Invio nota per ticket ${this.ticket.id}: "${messageContent}"`);
      this.isSending = true;

      const notePayload: AddNoteTicketHistory = {
        "changeCode": "AGGIUNTA_NOTA_DIPENDENTE",
        "modifiedAt": new Date().toISOString(),
        "note": messageContent
      };

      this.newMessage = '';

      this.addNoteSubscription = this.ticketHistoryService.addNoteToTicketHistory(this.ticket.id, notePayload)
        .subscribe({
          next: () => {
            console.log('Richiesta POST per addNote completata con successo.');
            this.isSending = false;
          },
          error: (err) => {
            console.error("Errore durante l'invio della nota:", err);
            this.messageService.add({ severity: 'error', summary: 'Errore Invio', detail: 'Impossibile inviare la nota. Riprova.' });
            this.newMessage = messageContent;
            this.isSending = false;
          }
        });
    }
  }

  openTicket(event: Event) {

    this.confirmationService.confirm({
      target: event.target as EventTarget,
      message: 'Sei sicuro di voler accettare questo Ticket?',
      header: 'Accettazione',
      closable: true,
      closeOnEscape: true,
      icon: 'pi pi-exclamation-triangle',
      rejectButtonProps: {
        label: 'Annulla',
        severity: 'secondary',
        outlined: true,
      },
      acceptButtonProps: {
        label: 'Accetta',
      },
      accept: () => {

        this.ticketService.changeStatus(this.ticket!.id, "IN_LAVORAZIONE").subscribe({
          next: (res) => {
            this.ticket = res;
            this.messageService.add({ severity: 'success', summary: 'Accettato', detail: 'Hai accettato il ticket con successo' });
          }, error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Errore',
              detail: "Errore durante l'apertura del ticket. Riprova",
              life: 3000,
            });
          }
        })

      },
      reject: () => { },
    });


  }

  rejectTicket(event: Event) {

    this.confirmationService.confirm({
      target: event.target as EventTarget,
      message: 'Sei sicuro di voler rifiutare questo Ticket?',
      header: 'Rifiutare',
      closable: true,
      closeOnEscape: true,
      icon: 'pi pi-exclamation-triangle',
      rejectButtonProps: {
        label: 'Annulla',
        severity: 'secondary',
        outlined: true,
      },
      acceptButtonProps: {
        label: 'Rifiuta',
        severity: 'danger',
      },
      accept: () => {

        this.ticketService.changeStatus(this.ticket!.id, "RIFIUTATO").subscribe({
          next: (res) => {
            this.ticket = res;
            this.messageService.add({ severity: 'success', summary: 'Rifiutato', detail: 'Hai rifiutato il ticket con successo' });
          }, error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Errore',
              detail: "Errore durante il rifiuto del ticket. Riprova",
              life: 3000,
            });
          }
        })

      },
      reject: () => { },
    });


  }

  closeTicket(event: Event) {
    this.confirmationService.confirm({
      target: event.target as EventTarget,
      message: 'Sei sicuro di voler chiudere questo Ticket?',
      header: 'Chiusura',
      closable: true,
      closeOnEscape: true,
      icon: 'pi pi-exclamation-triangle',
      rejectButtonProps: {
        label: 'Annulla',
        severity: 'secondary',
        outlined: true,
      },
      acceptButtonProps: {
        label: 'Chiudi',
        severity: 'info',
      },
      accept: () => {

        this.ticketService.changeStatus(this.ticket!.id, "RISOLTO").subscribe({
          next: (res) => {
            this.ticket = res;
            this.messageService.add({ severity: 'success', summary: 'Chiuso', detail: 'Hai chiuso il ticket con successo' });
          }, error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Errore',
              detail: "Errore durante la chiusura del ticket. Riprova",
              life: 3000,
            });
          }
        })

      },
      reject: () => { },
    });

  }

  scrollToBottom(): void {
    setTimeout(() => {
      try {
        if (this.scrollPanel && this.scrollPanel.contentViewChild && this.scrollPanel.contentViewChild.nativeElement) {
          const container = this.scrollPanel.contentViewChild.nativeElement;
          container.scrollTop = container.scrollHeight;
        }
      } catch (err) {
        console.error("Errore durante lo scroll:", err);
      }
    }, 100);
  }

  toggleDetails() {
    this.showDetails = !this.showDetails;
  }

  goBack() {
    this.backToTable.emit();
  }

  formatDate(dateInput: string | Date): string {
    try {
      const date = (typeof dateInput === 'string') ? new Date(dateInput) : dateInput;
      if (isNaN(date.getTime())) {
        return dateInput.toString();
      }
      return date.toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' }) + ' ' +
        date.toLocaleDateString('it-IT', { day: '2-digit', month: '2-digit', year: '2-digit' });
    } catch (e) {
      return dateInput.toString();
    }
  }

  getUserRoleAndId(): void {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);
        this.userRole = (user.role === "SUPERADMIN" || user.role === "ADMIN") ? "admin" : "employee";
        this.userId = Number(user.idUser);
        if (isNaN(this.userId) || this.userId === 0) {
          console.error("ID utente non valido recuperato da sessionStorage:", user.idUser);
        }
      } catch (error) {
        console.error("Errore nel parsing dei dati utente da sessionStorage:", error);
      }
    } else {
      console.warn("Dati utente non trovati in sessionStorage ('userEasyAdmin').");
      this.userRole = 'employee';
      this.userId = 0;
    }
    console.log(`Ruolo utente: ${this.userRole}, ID Utente: ${this.userId}`);
  }

  getSeverityTicket(status: any): "success" | "secondary" | "info" | "warn" | "danger" | "contrast" {
    switch (status.toLocaleLowerCase()) {
      case 'aperto': return 'warn';
      case 'in_lavorazione': return 'info';
      case 'risolto': return 'success';
      case 'rifiutato': return 'danger';

      default: return 'success';
    }
  }

  mapRestHistoryMessageToMessage(msg: TicketHistoryMessage, senderType: 'admin' | 'employee'): Message {
    return {
      id: msg.id,
      idUser: msg.idUser,
      sender: senderType,
      content: msg.note,
      timestamp: this.formatDate(msg.modifiedAt),
      email: msg.email
    };
  }

  mapTicketHistoryToMessage(history: TicketHistory): Observable<Message> {
    const senderType = history.changeCode === 'AGGIUNTA_NOTA_ADMIN' ? 'admin' : 'employee';
    console.log("mapTicketHistoryToMessage: Tentativo di fetch utente per messaggio. User ID:", history.fkIdUser);

    if (history.fkIdUser === null || history.fkIdUser === undefined) {
      console.warn("mapTicketHistoryToMessage: fkIdUser mancante o non valido nell'oggetto history. Impossibile recuperare l'email.", history);
      return of({
        id: history.id,
        idUser: -1,
        sender: senderType,
        content: history.note!,
        timestamp: this.formatDate(history.modifiedAt),
        email: 'Utente sconosciuto'
      });
    }

    return this.userService.getUserById(history.fkIdUser).pipe(
      map(response => {
        console.log("mapTicketHistoryToMessage: Dati utente recuperati con successo:", response);
        const userEmail = response && response.user && response.user.email ? response.user.email : 'Email non trovata';
        return {
          id: history.id,
          idUser: history.fkIdUser!,
          sender: senderType,
          content: history.note!,
          timestamp: this.formatDate(history.modifiedAt),
          email: userEmail
        };
      }),
      catchError(err => {
        console.error(`mapTicketHistoryToMessage: Errore nel recupero dell'utente (ID: ${history.fkIdUser}) per messaggio WS:`, err);
        return of({
          id: history.id,
          idUser: history.fkIdUser!,
          sender: senderType,
          content: history.note!,
          timestamp: this.formatDate(history.modifiedAt),
          email: 'Errore recupero email'
        });
      }),
      take(1)
    );
  }


}
