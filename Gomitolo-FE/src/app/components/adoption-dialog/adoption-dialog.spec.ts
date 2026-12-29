import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AdoptionDialog } from './adoption-dialog';

describe('AdoptionDialog', () => {
  let component: AdoptionDialog;
  let fixture: ComponentFixture<AdoptionDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdoptionDialog],
    }).compileComponents();

    fixture = TestBed.createComponent(AdoptionDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
