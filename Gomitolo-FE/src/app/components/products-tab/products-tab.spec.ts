import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ProductsTab } from './products-tab';

describe('ProductsTab', () => {
  let component: ProductsTab;
  let fixture: ComponentFixture<ProductsTab>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductsTab],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ProductsTab);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
