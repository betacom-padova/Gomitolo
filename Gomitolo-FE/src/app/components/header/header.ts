import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { AuthService } from '../../services/auth-service';

@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  // DEPENDENCY INJECTION

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  // AUTHENTICATION STATE

  // Read the authentication state from AuthService
  readonly isLoggedIn = this.authService.isLogged;

  // =====================================
  // CARRELLO
  // =====================================

  /*
   * CONTATORE TEMPORANEO:
   *
   * Rappresenta il numero totale di prodotti
   * presenti nel carrello.
   *
   * Da collegare successivamente al CartService.
   */

  cartCount: number = 0;

  // LOGOUT

  // Clear the authentication state and redirect to the home page
  logout(): void {
    this.authService.logout();

    this.router.navigate(['/']);
  }

  // =====================================
  // GESTIONE CARRELLO
  // =====================================

  /*
   * Aggiunge prodotti al contatore.
   *
   * quantity indica quanti prodotti aggiungere.
   *
   * FUTURO COLLEGAMENTO:
   *
   * Il CartService dovrà gestire:
   * - Aggiunta prodotti.
   * - Quantità dei singoli prodotti.
   * - Rimozione prodotti.
   * - Aggiornamento del totale.
   *
   * Il componente Header dovrà limitarsi
   * a leggere il numero totale dal servizio.
   */

  addToCart(quantity: number = 1): void {
    this.cartCount += quantity;
  }

  /*
   * Svuota il contatore del carrello.
   *
   * Funzione temporanea, da sostituire
   * con il metodo corrispondente del CartService.
   */

  clearCart(): void {
    this.cartCount = 0;
  }
}
