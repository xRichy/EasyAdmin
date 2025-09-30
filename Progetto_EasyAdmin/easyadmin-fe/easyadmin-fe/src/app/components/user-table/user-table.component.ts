import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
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
import { PaginatorModule } from 'primeng/paginator';
import { UserService } from '../../services/user.service';
import { User } from '../../model/user/user.model';
import { DatePickerModule } from 'primeng/datepicker';
import { PopoverModule } from 'primeng/popover';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-user-table',
  standalone: true,
  imports: [CommonModule, TableModule, TagModule, DialogModule,
    FormsModule, ButtonModule, InputTextModule, MessageModule,
    ToastModule, AvatarModule, AvatarGroupModule, SelectModule,
    DatePickerModule, PaginatorModule, PopoverModule,
    TooltipModule],
  templateUrl: './user-table.component.html',
  styleUrls: ['./user-table.component.css'],
  providers: [MessageService]
})
export class UserTableComponent implements OnInit {

  maxUsersPerPage: number = 10;
  users: any[] = [];
  totalRecords: number = 0;
  loading: boolean = true;

  displayEditDialog: boolean = false;
  displayDeleteDialog: boolean = false;
  displayCreateDialog: boolean = false;
  displayFilterDialog: boolean = false;

  @ViewChild('dt') dt!: Table;

  selectedUser: any = [];
  newUser: User = this.resetUser();
  errorMessage: string = '';
  roles = [
    { label: 'Superadmin', value: 'SUPERADMIN' },
    { label: 'Admin', value: 'ADMIN' },
    { label: 'Employee', value: 'EMPLOYEE' }
  ];

  filters = [
    { label: 'name', value: null, op: "text", placeholder: "Nome" },
    { label: 'surname', value: null, op: "text", placeholder: "Cognome" },
    { label: 'email', value: null, op: "text", placeholder: "Email" },
    { label: 'phone', value: null, op: "text", placeholder: "Telefono" },
    { label: 'role', value: null, op: "select", placeholder: "Ruolo" },
  ]

  availableAvatar = [
    { name: 'Avatar 1', imageUrl: "https://mir-s3-cdn-cf.behance.net/project_modules/max_1200/9198ce95636919.5f60f2dda90ca.jpg" },
    { name: 'Avatar 2', imageUrl: "https://i.pinimg.com/236x/2e/fe/11/2efe116eac77b4939bcb5d0e6948ceb1.jpg" },
    { name: 'Avatar 3', imageUrl: "https://i.pinimg.com/736x/88/db/6f/88db6fd38202de80d7c7c3964783cb04.jpg" },
    { name: 'Avatar 4', imageUrl: "https://i.pinimg.com/736x/39/a4/71/39a47159059f38a954d77e5dcae6f0db.jpg" },
    { name: 'Avatar 5', imageUrl: "https://i.pinimg.com/736x/11/c8/ea/11c8ea75f264cf80ed9ed5f2e900c340.jpg" },
    { name: 'Avatar 6', imageUrl: "https://i.pinimg.com/736x/4f/a7/e5/4fa7e50f52bb387fd4d41382eaaf4dd3.jpg" },
    { name: 'Avatar 7', imageUrl: "https://i.pinimg.com/1200x/7b/4a/d5/7b4ad5de8deae9c84f2e157a73bd031d.jpg" },
    { name: 'Avatar 8', imageUrl: "https://i.pinimg.com/originals/e1/45/a5/e145a59550597c46201c1ea6e25fcd6e.jpg" }
  ];
  filteredRoles: any[] = [];

  userRole: string = '';

  constructor(private userService: UserService, private messageService: MessageService) { }

  ngOnInit(): void {
    this.getUserRoleAndId()
  }

  searchRole(event: any) {
    const query = event.query.toLowerCase();
    this.filteredRoles = this.roles.filter(role => role.label.toLowerCase().includes(query));
  }

  onSelect(event: any) {
    console.log('select' + event);

  }


  loadUsers(page: number, pageSize: number) {
    this.loading = true;

    const filterObj: any = {};
    if (this.userRole === 'admin') {
      this.filters.forEach(filter => {
        if (filter.value) {
          filterObj[filter.label] = filter.value;
        }
      })
    }

    this.userService.getUsers(page, pageSize, filterObj).subscribe({
      next: (response) => {
        this.users = response.content;
        this.totalRecords = response.page.totalElements;
        this.loading = false;
      },
      error: (err) => {
        this.users = [];
        this.loading = false;
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore nel caricamento utenti: ' + err.error.message });
      }
    });
  }

  onPageChange(event: any) {
    this.loadUsers(event.first / event.rows, event.rows);
  }

  getSeverity(role: string): any {
    switch (role.toLowerCase()) {
      case 'superadmin': return 'danger';
      case 'admin': return 'help';
      case 'employee': return 'info';
      default: return 'success';
    }
  }

  editUser(user: any) {
    this.selectedUser = { ...user };
    this.displayEditDialog = true;
  }

  deleteUser(user: any) {
    this.selectedUser = user;
    this.displayDeleteDialog = true;
  }

  createUser() {
    if (this.newUser.imageUrl === "") {
      this.newUser.imageUrl = "https://i2.wp.com/vdostavka.ru/wp-content/uploads/2019/05/no-avatar.png?fit=512%2C512&ssl=1"
    }
    this.newUser.id = null;
    console.log(this.newUser)
    this.userService.createUser(this.newUser).subscribe({
      next: (res) => {

        this.newUser = this.resetUser();
        this.displayCreateDialog = false;
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Utente creato con successo' });
        this.reloadTable()
      },
      error: (err) => {
        console.log(err);
        this.errorMessage = 'Errore creazione utente'
      }
    });
  }

  reloadTable() {
    this.dt.reset();
  }

  confirmDelete() {
    this.userService.deleteUser(this.selectedUser.id).subscribe({
      next: () => {
        this.reloadTable()
        //this.loadUsers(0, this.maxUsersPerPage);
        this.displayDeleteDialog = false;
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Utente eliminato' });
      },
      error: () => {
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: 'Errore eliminazione utente' });
      }
    });
  }

  saveUser() {
    this.userService.updateUser(this.selectedUser).subscribe((res) => {

      this.displayEditDialog = false;
      this.messageService.add({ severity: 'success', summary: 'Successo', detail: 'Utente modificato con successo' });
      let userInfo = sessionStorage.getItem("User-Sidebar") ? JSON.parse(sessionStorage.getItem("User-Sidebar")!) : null;
      this.reloadTable();
      if (userInfo.id === res.user.id) {
        sessionStorage.setItem("User-Sidebar", JSON.stringify(res.user))
        window.location.reload();
      }

    });
  }

  resetDialogs() {
    this.displayEditDialog = false;
    this.displayDeleteDialog = false;
    this.displayCreateDialog = false;
    this.errorMessage = '';
    this.newUser = this.resetUser();
    this.selectedUser = null;
  }

  private resetUser(): User {
    return {
      id: null,
      name: "",
      surname: "",
      email: "",
      password: "",
      phone: "",
      imageUrl: "",
      role: ""
    };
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
      } catch (error) {
        console.error("Errore nel parsing dei dati dell'utente:", error);
      }
    } else {
      console.warn("Nessun utente trovato in sessionStorage.");
    }
  }


  removeFilter(label: string) {
    const filter = this.filters.find(f => f.label === label);
    if (filter) {
      filter.value = null;
    }
    this.reloadTable();
  }

  resetFilters() {
    this.filters.forEach((el) => {
      el.value = null;
    })
    this.messageService.add({ severity: 'success', summary: 'Rimossi', detail: 'Rimossi tutti i filtri con successo' });
    this.reloadTable()
    //this.loadUsers(0, this.maxUsersPerPage);

  }

  filterTicket() {
    console.log(this.filters)

    this.reloadTable()
    //this.loadUsers(0, this.maxUsersPerPage);
    this.displayFilterDialog = false;
  }

  loadUsersLazy(event: TableLazyLoadEvent) {
    let rows = event.rows ?? 1
    if (event.rows === 0)
      rows = 10
    this.loadUsers((event.first ?? 0) / rows, 10);
  }

}
