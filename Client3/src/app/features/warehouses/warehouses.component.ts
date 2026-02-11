import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  WarehouseService,
  Warehouse,
  WarehouseCreate
} from '../../core/services/warehouse.service';
import { Address } from '../../core/services/address.service';

@Component({
  selector: 'app-warehouses',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './warehouses.component.html',
  styleUrls: ['./warehouses.component.css']
})
export class WarehousesComponent implements OnInit {
  warehouses: Warehouse[] = [];

  // поиск и сортировка на клиенте
  search: string = '';
  sortBy: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  // новая запись
  newWarehouse = {
    name: '',
    country: '',
    city: '',
    street: ''
  };

  // редактируемый склад
  editingWarehouse: Warehouse | null = null;

  role: string = '';

  constructor(
    private warehouseService: WarehouseService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role') || '';
    this.loadWarehouses();
  }

  get isAdmin(): boolean {
    return this.role === 'admin';
  }

  get isManager(): boolean {
    return this.role === 'manager';
  }

  loadWarehouses(): void {
    this.warehouseService.getAll().subscribe(data => {
      this.warehouses = data;
    });
  }

  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  get filteredWarehouses(): Warehouse[] {
    let result = [...this.warehouses];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(w => {
        const name = w.name.toLowerCase();
        const addrString = this.formatAddress(w).toLowerCase();
        return name.includes(term) || addrString.includes(term);
      });
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let cmp = 0;

        if (this.sortBy === 'name') {
          cmp = a.name.localeCompare(b.name);
        } else if (this.sortBy === 'city') {
          const aCity = a.address?.city || '';
          const bCity = b.address?.city || '';
          cmp = aCity.localeCompare(bCity);
        }

        return this.sortDirection === 'asc' ? cmp : -cmp;
      });
    }

    return result;
  }

  addWarehouse(): void {
    if (!this.isAdmin) return;

    const w = this.newWarehouse;

    const name = w.name.trim();
    const country = w.country.trim();
    const city = w.city.trim();
    const street = w.street.trim();

    if (!name || !country || !city || !street) {
      alert('Название склада и все поля адреса должны быть заполнены');
      return;
    }

    const payload: WarehouseCreate = {
      name,
      address: {
        country,
        city,
        street
      }
    };

    this.warehouseService.add(payload).subscribe({
      next: () => {
        this.newWarehouse = {
          name: '',
          country: '',
          city: '',
          street: ''
        };
        this.loadWarehouses();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при создании склада');
      }
    });
  }

  editWarehouse(warehouse: Warehouse): void {
    if (!this.isAdmin) return;

    const addr: Address = warehouse.address
      ? { ...warehouse.address }
      : { id: 0, country: '', city: '', street: '' };

    this.editingWarehouse = {
      ...warehouse,
      address: addr
    };
  }

  saveWarehouse(): void {
    if (!this.isAdmin || !this.editingWarehouse) return;

    const w = this.editingWarehouse;

    const name = w.name.trim();
    if (!name) {
      alert('Название склада должно быть заполнено');
      return;
    }

    if (w.address) {
      const country = w.address.country.trim();
      const city = w.address.city.trim();
      const street = w.address.street.trim();

      if (!country || !city || !street) {
        alert('Страна, город и улица должны быть заполнены');
        return;
      }
    }

    this.warehouseService.update(w).subscribe({
      next: () => {
        this.editingWarehouse = null;
        this.loadWarehouses();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при обновлении склада');
      }
    });
  }

  deleteWarehouse(id: number): void {
    if (!this.isAdmin) return;

    if (confirm('Удалить склад?')) {
      this.warehouseService.delete(id).subscribe(() => this.loadWarehouses());
    }
  }

  cancelEdit(): void {
    this.editingWarehouse = null;
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  applyFilters(): void {
    this.loadWarehouses();
  }

  formatAddress(w: Warehouse): string {
    if (!w.address) return '-';
    const parts = [w.address.country, w.address.city, w.address.street]
      .filter(p => !!p && p.trim().length > 0);
    return parts.join(', ');
  }
}
