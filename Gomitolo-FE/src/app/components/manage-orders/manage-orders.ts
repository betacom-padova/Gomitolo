import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, DatePipe, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { OrdersService } from '../../services/orders-service';
import { Orders, OrderStatus } from '../../models/orders.model';

import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-manage-orders',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    DatePipe,
    CurrencyPipe,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCardModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './manage-orders.html',
  styleUrl: './manage-orders.css'
})
export class ManageOrders implements OnInit {

  private ordersService = inject(OrdersService);

  orders: Orders[] = [];
  filteredOrders: Orders[] = [];

  selectedOrder: Orders | null = null;

  searchText = '';
  selectedStatus = 'ALL';

  loading = false;
  errorMessage = '';

  displayedColumns: string[] = [
    'id',
    'createdAt',
    'total',
    'paymentMethod',
    'status',
    'actions'
  ];

  statuses: OrderStatus[] = [
    'PENDING',
    'CONFIRMED',
    'PROCESSING',
    'SHIPPED',
    'DELIVERED',
    'CANCELLED'
  ];

  ngOnInit(): void {
    this.loadOrders();
  }

  // =========================
  // LOAD ORDERS
  // =========================

  loadOrders(): void {

    this.loading = true;
    this.errorMessage = '';

    this.ordersService.getAll().subscribe({

      next: (data) => {

        this.orders = data ?? [];

        this.applyFilters();

        this.loading = false;
      },

      error: (error) => {

        console.error('Error loading orders:', error);

        this.errorMessage = 'Unable to load orders. Please try again.';

        this.loading = false;
      }

    });
  }

  // =========================
  // SEARCH AND FILTER
  // =========================

  applyFilters(): void {

    const search = this.searchText.trim().toLowerCase();

    this.filteredOrders = this.orders.filter(order => {

      const matchesId =
        order.id.toString().includes(search);

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        order.status === this.selectedStatus;

      return matchesId && matchesStatus;

    });

  }

  onSearchChange(): void {
    this.applyFilters();
  }

  onStatusChange(): void {
    this.applyFilters();
  }

  // =========================
  // ORDER DETAILS
  // =========================

  viewDetails(order: Orders): void {
    this.selectedOrder = order;
  }

  closeDetails(): void {
    this.selectedOrder = null;
  }

  // =========================
  // SOFT DELETE
  // =========================

  cancelOrder(order: Orders): void {

    if (order.status === 'CANCELLED' ||
        order.status === 'DELIVERED') {
      return;
    }

    const confirmed = window.confirm(
      `Are you sure you want to cancel order #${order.id}?`
    );

    if (!confirmed) {
      return;
    }

    this.ordersService.update({
      id: order.id,
      status: 'CANCELLED'
    }).subscribe({

      next: () => {

        this.loadOrders();

        if (this.selectedOrder?.id === order.id) {
          this.closeDetails();
        }

      },

      error: (error: any) => {

        console.error('Error cancelling order:', error);

        this.errorMessage =
          'Unable to cancel this order. Check whether the backend allows this operation.';

      }

    });

  }

  // =========================
  // STATISTICS
  // =========================

  get totalOrders(): number {
    return this.orders.length;
  }

  get pendingOrders(): number {
    return this.countByStatus('PENDING');
  }

  get processingOrders(): number {
    return this.countByStatus('PROCESSING');
  }

  get deliveredOrders(): number {
    return this.countByStatus('DELIVERED');
  }

  private countByStatus(status: OrderStatus): number {
    return this.orders.filter(order => order.status === status).length;
  }

  // =========================
  // STATUS STYLE
  // =========================

  getStatusClass(status: string): string {

    switch (status) {

      case 'PENDING':
        return 'status-pending';

      case 'CONFIRMED':
        return 'status-confirmed';

      case 'PROCESSING':
        return 'status-processing';

      case 'SHIPPED':
        return 'status-shipped';

      case 'DELIVERED':
        return 'status-delivered';

      case 'CANCELLED':
        return 'status-cancelled';

      default:
        return '';

    }

  }

}