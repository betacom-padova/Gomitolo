import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-admin-menu',
  styleUrl: './admin-menu.css',
  templateUrl: './admin-menu.html',
})
export class AdminMenu {

  // Titolo del menu
  title = 'Menu amministratore';
}
