import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CartItemDeleteDialog } from './cart-item-delete-dialog';

describe('CartItemDeleteDialog', () => {
  let component: CartItemDeleteDialog;
  let fixture: ComponentFixture<CartItemDeleteDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CartItemDeleteDialog],
    }).compileComponents();

    fixture = TestBed.createComponent(CartItemDeleteDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
