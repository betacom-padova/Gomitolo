
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AdminMenu } from './admin-menu';

describe('AdminMenuComponent', () => {
  let fixture: ComponentFixture<AdminMenu>;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminMenu],
      providers: [
        provideRouter([
          { path: 'manage-cats', component: AdminMenu },
          { path: 'manage-shop', component: AdminMenu },
          { path: 'manage-orders', component: AdminMenu },
          { path: 'manage-users', component: AdminMenu }
        ])
      ]
    }).compileComponents();

    router = TestBed.inject(Router);
    fixture = TestBed.createComponent(AdminMenu);
    fixture.detectChanges();
  });

  it('should create the admin menu', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should display the four menu links', () => {
    const links = fixture.nativeElement.querySelectorAll('nav a');

    expect(links.length).toBe(4);
  });

  it('should display the correct menu labels', () => {
    const links = fixture.nativeElement.querySelectorAll('nav a');

    expect(links[0].textContent.trim()).toBe('Gestione Gatti');
    expect(links[1].textContent.trim()).toBe('Gestione Negozio');
    expect(links[2].textContent.trim()).toBe('Gestione Ordini');
    expect(links[3].textContent.trim()).toBe('Gestione Utenti');
  });

  it('should have the correct navigation paths', () => {
    const links = fixture.nativeElement.querySelectorAll('nav a');

    expect(links[0].getAttribute('href')).toBe('/manage-cats');
    expect(links[1].getAttribute('href')).toBe('/manage-shop');
    expect(links[2].getAttribute('href')).toBe('/manage-orders');
    expect(links[3].getAttribute('href')).toBe('/manage-users');
  });

  it('should navigate to manage-shop when clicked', async () => {
    const links = fixture.nativeElement.querySelectorAll('nav a');

    links[1].click();

    await fixture.whenStable();

    expect(router.url).toBe('/manage-shop');
  });

  it('should have an accessible navigation label', () => {
    const nav = fixture.nativeElement.querySelector('nav');

    expect(nav.getAttribute('aria-label'))
      .toBe('Navigazione principale');
  });
});
