import { Component, signal } from '@angular/core';
import { MainLayout } from './components/main-layout/main-layout';
import { RouterOutlet } from '@angular/router';

@Component({
  imports: [MainLayout, RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Gomitolo-FE');
}
