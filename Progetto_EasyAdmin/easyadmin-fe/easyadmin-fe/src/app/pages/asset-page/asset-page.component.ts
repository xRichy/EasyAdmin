import { Component } from '@angular/core';
import { SideBarComponent } from '../../components/side-bar/side-bar.component';
import { AssetTableComponent } from '../../components/asset-table/asset-table.component';
import { MyAssetsComponent } from '../../components/my-assets/my-assets.component';

@Component({
  selector: 'app-asset-page',
  imports: [SideBarComponent, AssetTableComponent, MyAssetsComponent],
  templateUrl: './asset-page.component.html',
  styleUrl: './asset-page.component.css'
})
export default class AssetPageComponent {

  userId: number = 0;
  userRole: string = '';

  ngOnInit(): void {
    this.getUserRoleAndId();
  }


  getUserRoleAndId() {
    const userData = sessionStorage.getItem("userEasyAdmin");
    if (userData) {
      try {
        const user: any = JSON.parse(userData);
        this.userRole = user.role.toLowerCase()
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
