import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AddressService, Address } from '../../core/services/address.service';

@Component({
  selector: 'app-addresses',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './addresses.component.html',
  styleUrls: ['./addresses.component.css']
})
export class AddressesComponent implements OnInit {
  addresses: Address[] = [];

  search: string = '';
  sortBy: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  editingAddress: Address | null = null;

  role: string = '';

  constructor(
    private addressService: AddressService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role') || '';
    this.loadAddresses();
  }

  get isAdmin(): boolean {
    return this.role === 'admin';
  }

  get isManager(): boolean {
    return this.role === 'manager';
  }

  loadAddresses(): void {
    this.addressService.getAll().subscribe(data => {
      this.addresses = data;
    });
  }

  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  get filteredAddresses(): Address[] {
    let result = [...this.addresses];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(a =>
        a.country.toLowerCase().includes(term) ||
        a.city.toLowerCase().includes(term) ||
        a.street.toLowerCase().includes(term)
      );
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let cmp = 0;

        if (this.sortBy === 'country') {
          cmp = a.country.localeCompare(b.country);
        } else if (this.sortBy === 'city') {
          cmp = a.city.localeCompare(b.city);
        } else if (this.sortBy === 'street') {
          cmp = a.street.localeCompare(b.street);
        }

        return this.sortDirection === 'asc' ? cmp : -cmp;
      });
    }

    return result;
  }

  editAddress(a: Address): void {
    if (!this.isAdmin) return;
    this.editingAddress = { ...a };
  }

  saveAddress(): void {
    if (!this.isAdmin || !this.editingAddress) return;

    const a = this.editingAddress;

    const country = a.country.trim();
    const city = a.city.trim();
    const street = a.street.trim();

    if (!country || !city || !street) {
      alert('Страна, город и улица должны быть заполнены');
      return;
    }

    this.addressService.update(a.id, a).subscribe({
      next: () => {
        this.editingAddress = null;
        this.loadAddresses();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при обновлении адреса');
      }
    });
  }

  deleteAddress(id: number): void {
    if (!this.isAdmin) return;

    if (confirm('Удалить адрес?')) {
      this.addressService.delete(id).subscribe(() => this.loadAddresses());
    }
  }

  cancelEdit(): void {
    this.editingAddress = null;
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  applyFilters(): void {
    this.loadAddresses();
  }
}
