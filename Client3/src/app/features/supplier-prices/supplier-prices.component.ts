import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  SupplierService,
  Supplier
} from '../../core/services/supplier.service';
import {
  SupplierDrugService,
  SupplierDrug,
  SupplierDrugRequest
} from '../../core/services/supplier-drug.service';
import { DrugService, Drug } from '../../core/services/drug.service';

interface SupplierPricesBlock {
  supplier: Supplier;
  items: SupplierDrug[];
  loading: boolean;
  error: string | null;

  // поля для добавления новой записи
  newDrugId: number | null;
  newPrice: number | null;

  // фильтр по строке
  filter: string;
}

@Component({
  selector: 'app-supplier-prices',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './supplier-prices.component.html',
  styleUrls: ['./supplier-prices.component.css']
})
export class SupplierPricesComponent implements OnInit {

  blocks: SupplierPricesBlock[] = [];
  allDrugs: Drug[] = [];
  globalDrugSearch = '';

  role: string | null = null;
  canEdit = false;

  loadingSuppliers = false;
  errorSuppliers: string | null = null;

  loadingDrugs = false;
  errorDrugs: string | null = null;

  // текущее редактируемое лекарство и цена
  editingItem: SupplierDrug | null = null;
  editingPrice: number | null = null;

  constructor(
    private supplierService: SupplierService,
    private supplierDrugService: SupplierDrugService,
    private drugService: DrugService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role');
    this.canEdit = this.role === 'admin';

    this.loadDrugs();
    this.loadSuppliers();
  }

  // Переход на главную страницу
  goToMain(): void {
    this.router.navigate(['/main']);
  }

  // Загрузить все препараты
  loadDrugs(): void {
    this.loadingDrugs = true;
    this.errorDrugs = null;

    this.drugService.getAll().subscribe({
      next: (drugs) => {
        this.allDrugs = drugs;
        this.loadingDrugs = false;
      },
      error: (err) => {
        console.error(err);
        this.errorDrugs = 'Ошибка загрузки перечня препаратов';
        this.loadingDrugs = false;
      }
    });
  }

  // Загрузить всех поставщиков и их цены
  loadSuppliers(): void {
    this.loadingSuppliers = true;
    this.errorSuppliers = null;

    this.supplierService.getAll().subscribe({
      next: (suppliers) => {
        this.blocks = suppliers.map(s => ({
          supplier: s,
          items: [],
          loading: true,
          error: null,
          newDrugId: null,
          newPrice: null,
          filter: ''
        }));

        this.loadingSuppliers = false;

        this.blocks.forEach(block => this.loadPricesForSupplier(block));
      },
      error: (err) => {
        console.error(err);
        this.errorSuppliers = 'Ошибка загрузки списка поставщиков';
        this.loadingSuppliers = false;
      }
    });
  }

  // Загрузить список препаратов с ценами для конкретного поставщика
  loadPricesForSupplier(block: SupplierPricesBlock): void {
    block.loading = true;
    block.error = null;

    this.supplierDrugService.getBySupplier(block.supplier.id).subscribe({
      next: (items) => {
        block.items = items;
        block.loading = false;
      },
      error: (err) => {
        console.error(err);
        block.error = 'Ошибка загрузки списка препаратов для поставщика';
        block.loading = false;
      }
    });
  }

  getAvailableDrugsFor(block: SupplierPricesBlock): Drug[] {
    const term = this.globalDrugSearch.toLowerCase().trim();

    let result = this.allDrugs;
    if (term) {
      result = result.filter(d =>
        d.name.toLowerCase().includes(term) ||
        d.manufacturer.toLowerCase().includes(term)
      );
    }

    return result.filter(d =>
      !block.items.some(i => i.drug.id === d.id)
    );
  }

  getFilteredItems(block: SupplierPricesBlock): SupplierDrug[] {
    const term = block.filter.toLowerCase().trim();
    if (!term) {
      return block.items;
    }
    return block.items.filter(i =>
      i.drug.name.toLowerCase().includes(term) ||
      i.drug.manufacturer.toLowerCase().includes(term)
    );
  }

  editPrice(item: SupplierDrug): void {
    if (!this.canEdit) return;
    this.editingItem = item;
    this.editingPrice = item.price;
  }

  // Отмена редактирования
  cancelEdit(): void {
    this.editingItem = null;
    this.editingPrice = null;
  }

  // Добавить запись
  addPrice(block: SupplierPricesBlock): void {
    if (!this.canEdit) return;

    const supplierId = block.supplier.id;
    const drugId = block.newDrugId;
    const price = block.newPrice;

    if (!drugId || price == null || price <= 0) {
      alert('Выберите препарат и укажите корректную цену.');
      return;
    }

    const alreadyExists = block.items.some(i => i.id.drugId === drugId);
    if (alreadyExists) {
      alert('Этот препарат уже добавлен для данного поставщика.');
      return;
    }

    const request: SupplierDrugRequest = {
      supplierId,
      drugId,
      price
    };

    this.supplierDrugService.create(request).subscribe({
      next: (created) => {
        block.items.push(created);
        block.newDrugId = null;
        block.newPrice = null;
      },
      error: (err) => {
        console.error(err);
        alert('Ошибка при добавлении записи.');
      }
    });
  }

  // Сохранить новую цену
  savePrice(block: SupplierPricesBlock, item: SupplierDrug): void {
    if (!this.canEdit) return;
    if (this.editingItem !== item) return;

    const supplierId = item.id.supplierId;
    const drugId = item.id.drugId;
    const price = this.editingPrice;

    if (price == null || price <= 0) {
      alert('Цена должна быть больше нуля.');
      return;
    }

    this.supplierDrugService.updatePrice(supplierId, drugId, price).subscribe({
      next: (updated) => {
        item.price = updated.price;
        this.editingItem = null;
        this.editingPrice = null;
      },
      error: (err) => {
        console.error(err);
        alert('Ошибка при сохранении цены.');
      }
    });
  }

  // Удаление записи
  deletePrice(block: SupplierPricesBlock, item: SupplierDrug): void {
    if (!this.canEdit) return;

    if (!confirm(`Удалить препарат "${item.drug.name}" у поставщика "${block.supplier.name}"?`)) {
      return;
    }

    this.supplierDrugService
      .delete(item.id.supplierId, item.id.drugId)
      .subscribe({
        next: () => {
          block.items = block.items.filter(i =>
            !(i.id.supplierId === item.id.supplierId && i.id.drugId === item.id.drugId)
          );
        },
        error: (err) => {
          console.error(err);
          alert('Ошибка при удалении записи.');
        }
      });
  }

  formatMonths(value: number): string {
    const n = Math.abs(Math.trunc(value));
    const lastTwo = n % 100;
    const last = n % 10;

    let word = 'месяцев';
    if (lastTwo < 11 || lastTwo > 14) {
      if (last === 1) word = 'месяц';
      else if (last >= 2 && last <= 4) word = 'месяца';
    }

    return `${n} ${word}`;
  }

}
