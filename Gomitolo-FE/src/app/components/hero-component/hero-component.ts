import { Component, input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-hero-component',
  styleUrl: './hero-component.css',
  templateUrl: './hero-component.html',
})
export class HeroComponent {

  image = input.required<string>();
  alt = input.required<string>();

  tittle = input.required<string>();
  description = input<string>();
}
