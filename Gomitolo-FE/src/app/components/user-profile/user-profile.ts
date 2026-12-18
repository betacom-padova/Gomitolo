import { Component, inject, signal } from '@angular/core';

import { AuthService } from '../../services/auth-service';

import { ProfileDetails } from './profile-details/profile-details';
import { ProfileSecurity } from './profile-security/profile-security';
import { ProfileDelete } from './profile-delete/profile-delete';

// Available user profile sections
type ProfileSection = 'details' | 'security' | 'delete';

@Component({
  selector: 'app-user-profile',
  imports: [ProfileDetails, ProfileSecurity, ProfileDelete],
  templateUrl: './user-profile.html',
  styleUrl: './user-profile.css',
})
export class UserProfile {
  // DEPENDENCY INJECTION

  protected readonly authService = inject(AuthService);

  // COMPONENT STATE

  // Store the currently selected profile section
  readonly activeSection = signal<ProfileSection>('details');

  // SECTION SELECTION

  // Change the currently displayed profile section
  selectSection(section: ProfileSection): void {
    this.activeSection.set(section);
  }
}
