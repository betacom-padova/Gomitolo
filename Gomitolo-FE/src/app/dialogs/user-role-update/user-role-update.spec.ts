import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UserRoleUpdate } from './user-role-update';

describe('UserRoleUpdate', () => {
  let component: UserRoleUpdate;
  let fixture: ComponentFixture<UserRoleUpdate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserRoleUpdate],
    }).compileComponents();

    fixture = TestBed.createComponent(UserRoleUpdate);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
