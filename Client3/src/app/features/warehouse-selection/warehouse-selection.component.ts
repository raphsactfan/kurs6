import { Component, OnInit } from '@angular/core';
import { WarehouseService, WarehouseDrug } from '../../core/services/warehouse.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

export interface Warehouse {
  id: number;
  name: string;
}

@Component({
  selector: 'app-warehouse-selection',
  templateUrl: './warehouse-selection.component.html',
  styleUrls: ['./warehouse-selection.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class WarehouseSelectionComponent implements OnInit {
  warehouses: Warehouse[] = [];
  selectedWarehouseId: number | null = null;
  warehouseDrugs: WarehouseDrug[] = [];
  isLoading = true;
  errorMessage = '';

  search: string = '';
  sortBy: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  constructor(
    private warehouseService: WarehouseService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadWarehouses();
  }

  loadWarehouses(): void {
    this.warehouseService.getAll().subscribe({
      next: (data) => {
        this.warehouses = data;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке складов';
        this.isLoading = false;
      }
    });
  }

  loadWarehouseDrugs(): void {
    if (this.selectedWarehouseId === null) {
      this.warehouseDrugs = [];
      return;
    }

    this.warehouseService.getWarehouseDrugs(this.selectedWarehouseId).subscribe({
      next: (data) => {
        this.warehouseDrugs = data;
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке препаратов для склада';
      }
    });
  }

  // Фильтрация и сортировка
  get filteredDrugs(): WarehouseDrug[] {
    let result = [...this.warehouseDrugs];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(d =>
        d.drugName.toLowerCase().includes(term) ||
        d.manufacturer.toLowerCase().includes(term)
      );
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let comparison = 0;

        if (this.sortBy === 'drugName') {
          comparison = a.drugName.localeCompare(b.drugName);
        } else if (this.sortBy === 'manufacturer') {
          comparison = a.manufacturer.localeCompare(b.manufacturer);
        } else if (this.sortBy === 'quantity') {
          comparison = a.quantity - b.quantity;
        }

        return this.sortDirection === 'asc' ? comparison : -comparison;
      });
    }

    return result;
  }

  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  applyFilters(): void {
  }

  get selectedWarehouseName(): string {
    if (!this.selectedWarehouseId || this.warehouses.length === 0) {
      return '';
    }
    const warehouse = this.warehouses.find(w => w.id === this.selectedWarehouseId);
    return warehouse ? warehouse.name : '';
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  exportToExcel(): void {
    if (!this.selectedWarehouseId || !this.warehouseDrugs.length) {
      return;
    }

    const header = ['Препарат', 'Производитель', 'Количество'];

    const rows: string[] = [];
    rows.push(header.join(';'));

    this.warehouseDrugs.forEach(d => {
      const row = [
        d.drugName,
        d.manufacturer,
        d.quantity.toString().replace('.', ',')
      ];
      rows.push(row.join(';'));
    });

    const csvContent = '\uFEFF' + rows.join('\r\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);

    const safeName = this.selectedWarehouseName
      ? this.selectedWarehouseName.replace(/\s+/g, '_')
      : `warehouse_${this.selectedWarehouseId}`;

    const a = document.createElement('a');
    a.href = url;
    a.download = `warehouse_${safeName}_${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
