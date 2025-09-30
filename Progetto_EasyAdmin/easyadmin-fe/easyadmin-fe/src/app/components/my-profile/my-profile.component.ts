import { Component, Input } from '@angular/core';
import { BasicUser } from '../../model/user/user-basic-info.model';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-my-profile',
  imports: [],
  templateUrl: './my-profile.component.html',
  styleUrl: './my-profile.component.css'
})
export class MyProfileComponent {
  @Input() userId!: number;

  user: any = {}

  constructor(private userService: UserService) { }

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.userService.getUserById(this.userId).subscribe({
      next: (data) => {
        this.user = data.user;
      },
      error: (err) => {
        console.log(err)
      },
    });
  }

}
