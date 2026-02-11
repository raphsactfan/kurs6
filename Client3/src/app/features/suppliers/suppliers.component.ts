import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  SupplierService,
  Supplier,
  SupplierCreate
} from '../../core/services/supplier.service';
import { Address } from '../../core/services/address.service';

@Component({
  selector: 'app-suppliers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './suppliers.component.html',
  styleUrls: ['./suppliers.component.css']
})
export class SuppliersComponent implements OnInit {
  suppliers: Supplier[] = [];

  // поиск и сортировка на клиенте
  search: string = '';
  sortBy: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  // новая запись
  newSupplier = {
    name: '',
    contactPerson: '',
    phone: '',
    country: '',
    city: '',
    street: ''
  };

  // редактируемый поставщик
  editingSupplier: Supplier | null = null;

  role: string = '';

  constructor(
    private supplierService: SupplierService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role') || '';
    this.loadSuppliers();
  }

  get isAdmin(): boolean {
    return this.role === 'admin';
  }

  get isManager(): boolean {
    return this.role === 'manager';
  }

  loadSuppliers(): void {
    this.supplierService.getAll().subscribe(data => {
      this.suppliers = data;
    });
  }

  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  get filteredSuppliers(): Supplier[] {
    let result = [...this.suppliers];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(s =>
        s.name.toLowerCase().includes(term) ||
        (s.contactPerson || '').toLowerCase().includes(term) ||
        (s.phone || '').toLowerCase().includes(term)
      );
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let cmp = 0;

        if (this.sortBy === 'name') {
          cmp = a.name.localeCompare(b.name);
        } else if (this.sortBy === 'contactPerson') {
          cmp = (a.contactPerson || '').localeCompare(b.contactPerson || '');
        } else if (this.sortBy === 'phone') {
          cmp = (a.phone || '').localeCompare(b.phone || '');
        }

        return this.sortDirection === 'asc' ? cmp : -cmp;
      });
    }

    return result;
  }

  addSupplier(): void {
    if (!this.isAdmin) return;

    const s = this.newSupplier;

    const name = s.name.trim();
    const contactPerson = s.contactPerson.trim();
    const phone = s.phone.trim();
    const country = s.country.trim();
    const city = s.city.trim();
    const street = s.street.trim();

    if (!name || !contactPerson || !phone || !country || !city || !street) {
      alert('Все поля поставщика и адреса должны быть заполнены');
      return;
    }

    const payload: SupplierCreate = {
      name,
      contactPerson,
      phone,
      address: {
        country,
        city,
        street
      }
    };

    this.supplierService.add(payload).subscribe({
      next: () => {
        this.newSupplier = {
          name: '',
          contactPerson: '',
          phone: '',
          country: '',
          city: '',
          street: ''
        };
        this.loadSuppliers();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при создании поставщика');
      }
    });
  }

  editSupplier(supplier: Supplier): void {
    if (!this.isAdmin) return;

    const addr: Address = supplier.address
      ? { ...supplier.address }
      : { id: 0, country: '', city: '', street: '' };

    this.editingSupplier = {
      ...supplier,
      address: addr
    };
  }

  saveSupplier(): void {
    if (!this.isAdmin || !this.editingSupplier) return;

    const s = this.editingSupplier;

    const name = s.name.trim();
    const contactPerson = (s.contactPerson || '').trim();
    const phone = (s.phone || '').trim();

    if (!name || !contactPerson || !phone) {
      alert('Имя, контактное лицо и телефон должны быть заполнены');
      return;
    }

    if (s.address) {
      const country = s.address.country.trim();
      const city = s.address.city.trim();
      const street = s.address.street.trim();

      if (!country || !city || !street) {
        alert('Страна, город и улица должны быть заполнены');
        return;
      }
    }

    this.supplierService.update(s).subscribe({
      next: () => {
        this.editingSupplier = null;
        this.loadSuppliers();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при обновлении поставщика');
      }
    });
  }

  deleteSupplier(id: number): void {
    if (!this.isAdmin) return;

    if (confirm('Удалить поставщика?')) {
      this.supplierService.delete(id).subscribe(() => this.loadSuppliers());
    }
  }

  cancelEdit(): void {
    this.editingSupplier = null;
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  applyFilters(): void {
    this.loadSuppliers();
  }

  formatAddress(s: Supplier): string {
    if (!s.address) return '-';
    const parts = [s.address.country, s.address.city, s.address.street]
      .filter(p => !!p && p.trim().length > 0);
    return parts.join(', ');
  }
}
