import { Component } from '@angular/core';
import { HeroComponent } from '../hero-component/hero-component';
import { InfoCardComponent } from '../info-card-component/info-card-component';
import { title } from 'process';

@Component({
  imports: [HeroComponent, InfoCardComponent],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {

  readonly infoCards = [
    {
      image: '/img/dimhou-kitten-2536662_1920.jpg',
      alt: 'Volontari Gomitolo',
      title: 'Chi siamo',
      description: 'Gomitolo è un’associazione nata dall’amore per gli animali. Il nostro obiettivo è offrire protezione, cura e una nuova opportunità.',
      buttonText: 'Scopri di più',
      route: '/about'
    },
    {
      image: '/img/congerdesign-kittens-3535404_1920.jpg',
      alt: 'La nostra missione',
      title: 'La nostra missione',
      description: 'Ci impegniamo ogni giorno per garantire agli animali un ambiente sicuro, amorevole e rispettoso.',
      buttonText: 'Scopri di più',
      route: '/mission'
    },
    {
      image: '/img/dl239-cat-10335255_1920.jpg',
      alt: 'Animali in cerca di casa',
      title: 'Adotta un amico',
      description: 'Ogni animale merita una famiglia che lo ami. Scopri i nostri amici in cerca di casa.',
      buttonText: 'Scopri di più',
      route: '/gatti'
    }
  ];

}
