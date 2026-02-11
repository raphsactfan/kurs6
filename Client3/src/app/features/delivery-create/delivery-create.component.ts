import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Supplier, SupplierService } from '../../core/services/supplier.service';
import { Warehouse, WarehouseService } from '../../core/services/warehouse.service';
import { SupplierDrug, SupplierDrugService } from '../../core/services/supplier-drug.service';
import {
  DeliveryService,
  CreateDeliveryRequest,
  DeliveryItemRequest
} from '../../core/services/delivery.service';

interface SupplierDrugSelection {
  supplierDrug: SupplierDrug;
  quantity: number;
}

@Component({
  selector: 'app-delivery-create',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './delivery-create.component.html',
  styleUrls: ['./delivery-create.component.css']
})
export class DeliveryCreateComponent implements OnInit {

  suppliers: Supplier[] = [];
  warehouses: Warehouse[] = [];

  selectedSupplierId: number | null = null;
  selectedWarehouseId: number | null = null;

  supplierDrugSelections: SupplierDrugSelection[] = [];

  searchTerm: string = '';

  totalCost: number = 0;

  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private supplierService: SupplierService,
    private warehouseService: WarehouseService,
    private supplierDrugService: SupplierDrugService,
    private deliveryService: DeliveryService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadSuppliers();
    this.loadWarehouses();
  }

  // переход на главную
  goToMain(): void {
    this.router.navigate(['/main']);
  }

  private loadSuppliers(): void {
    this.supplierService.getAll().subscribe({
      next: suppliers => this.suppliers = suppliers,
      error: () => this.errorMessage = 'Ошибка при загрузке поставщиков'
    });
  }

  private loadWarehouses(): void {
    this.warehouseService.getAll().subscribe({
      next: warehouses => this.warehouses = warehouses,
      error: () => this.errorMessage = 'Ошибка при загрузке складов'
    });
  }

  onSupplierChange(): void {
    this.supplierDrugSelections = [];
    this.totalCost = 0;
    this.searchTerm = '';

    if (this.selectedSupplierId == null) {
      return;
    }

    this.supplierDrugService.getBySupplier(this.selectedSupplierId).subscribe({
      next: (list: SupplierDrug[]) => {
        this.supplierDrugSelections = list.map(sd => ({
          supplierDrug: sd,
          quantity: 0
        }));
        this.updateTotalCost();
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке препаратов поставщика';
      }
    });
  }

  onQuantityChange(): void {
    this.updateTotalCost();
  }

  private updateTotalCost(): void {
    let sum = 0;

    for (const row of this.supplierDrugSelections) {
      const price = row.supplierDrug.price || 0;
      const qty = row.quantity || 0;
      sum += price * qty;
    }

    this.totalCost = sum;
  }

  // Отфильтрованный список по строке поиска
  get filteredSupplierDrugSelections(): SupplierDrugSelection[] {
    const term = this.searchTerm.toLowerCase().trim();
    if (!term) {
      return this.supplierDrugSelections;
    }

    return this.supplierDrugSelections.filter(row =>
      row.supplierDrug.drug.name.toLowerCase().includes(term) ||
      row.supplierDrug.drug.manufacturer.toLowerCase().includes(term)
    );
  }

  createDelivery(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.selectedSupplierId == null) {
      this.errorMessage = 'Выберите поставщика';
      return;
    }

    if (this.selectedWarehouseId == null) {
      this.errorMessage = 'Выберите склад';
      return;
    }

    const userIdStr = localStorage.getItem('id');
    if (!userIdStr) {
      this.errorMessage = 'Не удалось определить ответственного пользователя (нет id в localStorage)';
      return;
    }

    const responsibleUserId = Number(userIdStr);
    if (isNaN(responsibleUserId)) {
      this.errorMessage = 'Некорректный id пользователя в localStorage';
      return;
    }

    const items: DeliveryItemRequest[] = this.supplierDrugSelections
      .filter(row => row.quantity && row.quantity > 0)
      .map(row => ({
        drugId: row.supplierDrug.drug.id,
        quantity: row.quantity
      }));

    if (items.length === 0) {
      this.errorMessage = 'Укажите количество хотя бы для одного препарата';
      return;
    }

    const request: CreateDeliveryRequest = {
      supplierId: this.selectedSupplierId,
      warehouseId: this.selectedWarehouseId,
      responsibleUserId: responsibleUserId,
      items: items
    };

    this.isSubmitting = true;

    this.deliveryService.create(request).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.successMessage = 'Поставка успешно создана';
        // можно сбросить форму
        this.supplierDrugSelections.forEach(row => row.quantity = 0);
        this.updateTotalCost();
      },
      error: () => {
        this.isSubmitting = false;
        this.errorMessage = 'Ошибка при создании поставки';
      }
    });
  }

}
