import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CheckboxModule } from 'primeng/checkbox';
import { InputTextModule } from 'primeng/inputtext';
import { CardModule } from 'primeng/card';
import { ImageModule } from 'primeng/image';
import { ButtonModule } from 'primeng/button';
import { SplitterModule } from 'primeng/splitter';
import { DividerModule } from 'primeng/divider';
import { MessageService } from 'primeng/api';
import { MessageModule } from 'primeng/message';
import { ToastModule } from 'primeng/toast';
import { Router } from '@angular/router';
import { LoginService } from '../../services/login.service';
import { LoginUser } from '../../model/auth/login-user.model';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login-page',
  imports: [CommonModule, CheckboxModule, InputTextModule, CardModule, ImageModule,
    ButtonModule, SplitterModule, DividerModule, FormsModule, MessageModule, ToastModule],
  templateUrl: './login-page.component.html',
  styleUrl: './login-page.component.css',
  providers: [MessageService]
})
export default class LoginPageComponent {
  email: string = '';
  password: string = '';
  errorMessage: string = '';
  loading: boolean = false;

  constructor(private loginService: LoginService, private router: Router, private messageService: MessageService) { }

  onLogin(): void {
    const userLogin: LoginUser = { email: this.email, password: this.password };
    this.loading = true;
    this.loginService.loginUser(userLogin).subscribe({
      next: () => {
        const user = this.loginService.getUserInfo();
        console.log("Login avvenuto con successo: ", user);
        this.messageService.add({ severity: 'success', summary: 'Successo', detail: '✅ Loggato con successo' });
        this.loading = false;
        if (user.role === "ADMIN" || user.role === "SUPERADMIN") {
          this.router.navigate(['/dashboard']);
        } else {
          this.router.navigate(['/asset']);
        }
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = "Credenziali non valide. Riprova.";
        this.messageService.add({ severity: 'error', summary: 'Errore', detail: '❌Errore durante il login. Riprova' });
      }
    });
  }

}
