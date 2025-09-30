import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';

@Component({
  selector: 'app-access-denied-page',
  imports: [ButtonModule],
  templateUrl: './access-denied-page.component.html',
  styleUrl: './access-denied-page.component.css'
})
export default class AccessDeniedPageComponent {


  constructor(private router: Router) { }

  navigateTo(path: string) {
    this.router.navigate([path]);
  }

}
