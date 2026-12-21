import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from '../header/header';
import { Footer } from '../footer/footer';
import { AdminMenu } from '../admin-menu/admin-menu';
import { AuthService } from '../../services/auth-service';

@Component({
  imports: [RouterOutlet, Header, Footer, AdminMenu],
  selector: 'app-main-layout',
  styleUrl: './main-layout.css',
  templateUrl: './main-layout.html',
})
export class MainLayout {
  // Inject AuthService
  private readonly authService = inject(AuthService);

  // Check whether the logged-in user is an admin
  readonly isAdmin = this.authService.isAdmin;
}
