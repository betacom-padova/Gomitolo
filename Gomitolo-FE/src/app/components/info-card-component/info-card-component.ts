import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-info-card-component',
  styleUrl: './info-card-component.css',
  templateUrl: './info-card-component.html',
})
export class InfoCardComponent {
  image = input.required<string>();
  alt = input.required<string>();

  title = input.required<string>();
  description = input.required<string>();

  buttonText = input<string>();
  route = input<string>();
}
