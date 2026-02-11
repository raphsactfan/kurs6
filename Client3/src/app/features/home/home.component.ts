import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent {
  login = '';
  password = '';
  loginError = '';

  constructor(private authService: AuthService) {}

  onLogin() {
    this.authService.login({ login: this.login, password: this.password }).subscribe({
      next: () => {
        this.loginError = '';
        window.location.href = '/main';
      },
      error: () => {
        this.loginError = 'Неверный логин или пароль';
      }
    });
  }
}
