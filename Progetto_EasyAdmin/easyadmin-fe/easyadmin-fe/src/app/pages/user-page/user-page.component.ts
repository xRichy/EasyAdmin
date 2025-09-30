import { Component } from '@angular/core';
import { UserTableComponent } from '../../components/user-table/user-table.component';
import { SideBarComponent } from '../../components/side-bar/side-bar.component';
import { MyProfileComponent } from '../../components/my-profile/my-profile.component';

@Component({
  selector: 'app-user-page',
  imports: [UserTableComponent, SideBarComponent, MyProfileComponent],
  templateUrl: './user-page.component.html',
  styleUrl: './user-page.component.css'
})
export default class UserPageComponent {

  userRole: string = '';
  userId: number = 0;

  ngOnInit(): void {
    this.getUserRoleAndId();
  }


  getUserRoleAndId() {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);
        if (user.role === "SUPERADMIN") {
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

}
