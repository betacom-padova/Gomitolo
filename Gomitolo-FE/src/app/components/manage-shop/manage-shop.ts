import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatIcon } from '@angular/material/icon';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [MatCardModule, MatFormFieldModule, MatSelectModule, MatIcon, FormsModule],
  standalone: true,
  selector: 'app-manage-shop',
  styleUrl: './manage-shop.css',
  templateUrl: './manage-shop.html',
})
export class ManageShop {

}
