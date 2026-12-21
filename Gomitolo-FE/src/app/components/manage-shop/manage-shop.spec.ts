import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ManageShop } from './manage-shop';

describe('ManageShop', () => {
  let component: ManageShop;
  let fixture: ComponentFixture<ManageShop>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManageShop],
    }).compileComponents();

    fixture = TestBed.createComponent(ManageShop);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
