
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';

@Component({
  selector: 'app-header',
  imports: [
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {

  // =====================================
  // AUTENTICAZIONE UTENTE
  // =====================================

  /*
   * STATO TEMPORANEO:
   *
   * false = utente non autenticato
   * true  = utente autenticato
   *
   * Da sostituire con lo stato reale
   * fornito dall'AuthService.
   */

  isLoggedIn: boolean = true;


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


  constructor(private router: Router) {}


  // =====================================
  // LOGOUT
  // =====================================

  /*
   * LOGOUT TEMPORANEO:
   *
   * Imposta l'utente come non autenticato
   * e lo reindirizza alla homepage.
   *
   * FUTURO COLLEGAMENTO:
   *
   * Quando sarà disponibile AuthService,
   * sostituire la logica temporanea con:
   *
   * this.authService.logout();
   *
   * L'AuthService dovrà occuparsi di:
   * - Eliminare il token di autenticazione.
   * - Aggiornare lo stato dell'utente.
   * - Gestire la sessione.
   */

  logout(): void {
    this.isLoggedIn = false;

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
