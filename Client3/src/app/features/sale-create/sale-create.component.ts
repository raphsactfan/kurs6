import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Client, ClientService } from '../../core/services/client.service';
import {
  Warehouse,
  WarehouseService,
  WarehouseDrug
} from '../../core/services/warehouse.service';

import {
  SupplierDrug,
  SupplierDrugService
} from '../../core/services/supplier-drug.service';

import {
  SaleService,
  CreateSaleRequest,
  SaleItemRequest
} from '../../core/services/sale.service';

interface WarehouseDrugSelection {
  warehouseDrug: WarehouseDrug;
  minSupplierPrice: number | null;
  quantityToSell: number;
  salePrice: number | null;
}

@Component({
  selector: 'app-sale-create',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sale-create.component.html',
  styleUrls: ['./sale-create.component.css']
})
export class SaleCreateComponent implements OnInit {

  clients: Client[] = [];
  warehouses: Warehouse[] = [];

  selectedWarehouseId: number | null = null;

  useExistingClient: boolean = true;
  selectedClientId: number | null = null;

  // новый клиент
  newClientName: string = '';
  newClientPhone: string = '';
  newClientCountry: string = '';
  newClientCity: string = '';
  newClientStreet: string = '';

  warehouseDrugSelections: WarehouseDrugSelection[] = [];

  allSupplierDrugs: SupplierDrug[] = [];

  // поиск по препаратам
  searchTerm: string = '';

  totalCost: number = 0;

  isSubmitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private clientService: ClientService,
    private warehouseService: WarehouseService,
    private supplierDrugService: SupplierDrugService,
    private saleService: SaleService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadClients();
    this.loadWarehouses();
    this.loadSupplierDrugs();
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  private loadClients(): void {
    this.clientService.getAll().subscribe({
      next: clients => this.clients = clients,
      error: () => this.errorMessage = 'Ошибка при загрузке клиентов'
    });
  }

  private loadWarehouses(): void {
    this.warehouseService.getAll().subscribe({
      next: warehouses => this.warehouses = warehouses,
      error: () => this.errorMessage = 'Ошибка при загрузке складов'
    });
  }

  private loadSupplierDrugs(): void {
    this.supplierDrugService.getAll().subscribe({
      next: list => this.allSupplierDrugs = list,
      error: () => this.errorMessage = 'Ошибка при загрузке цен поставщиков'
    });
  }

  onWarehouseChange(): void {
    this.warehouseDrugSelections = [];
    this.totalCost = 0;
    this.searchTerm = '';

    if (this.selectedWarehouseId == null) {
      return;
    }

    this.warehouseService.getWarehouseDrugs(this.selectedWarehouseId).subscribe({
      next: (list: WarehouseDrug[]) => {
        this.warehouseDrugSelections = list.map(wd => {
          const prices = this.allSupplierDrugs
            .filter(sd => sd.drug.id === wd.drugId)
            .map(sd => sd.price);

          const minSupplierPrice =
            prices.length > 0 ? Math.min(...prices) : null;

          return {
            warehouseDrug: wd,
            minSupplierPrice: minSupplierPrice,
            quantityToSell: 0,
            salePrice: minSupplierPrice
          };
        });

        this.updateTotalCost();
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке содержимого склада';
      }
    });
  }

  onSelectionChange(): void {
    this.updateTotalCost();
  }

  private updateTotalCost(): void {
    let sum = 0;
    for (const row of this.warehouseDrugSelections) {
      const price = row.salePrice || 0;
      const qty = row.quantityToSell || 0;
      sum += price * qty;
    }
    this.totalCost = sum;
  }

  get filteredWarehouseDrugSelections(): WarehouseDrugSelection[] {
    const term = this.searchTerm.toLowerCase().trim();
    if (!term) {
      return this.warehouseDrugSelections;
    }

    return this.warehouseDrugSelections.filter(row =>
      row.warehouseDrug.drugName.toLowerCase().includes(term) ||
      row.warehouseDrug.manufacturer.toLowerCase().includes(term)
    );
  }

  onClientModeChange(): void {
    this.errorMessage = '';
  }

  private validateClient():
    { clientId?: number; newClient?: any } | null {

    if (this.useExistingClient) {
      if (this.selectedClientId == null) {
        this.errorMessage = 'Выберите клиента';
        return null;
      }
      return { clientId: this.selectedClientId };
    } else {
      if (!this.newClientName.trim()) {
        this.errorMessage = 'Введите имя нового клиента';
        return null;
      }
      if (!this.newClientCountry.trim() ||
        !this.newClientCity.trim() ||
        !this.newClientStreet.trim()) {
        this.errorMessage = 'Заполните адрес нового клиента (страна, город, улица)';
        return null;
      }

      const newClient = {
        name: this.newClientName.trim(),
        phone: this.newClientPhone.trim(),
        address: {
          country: this.newClientCountry.trim(),
          city: this.newClientCity.trim(),
          street: this.newClientStreet.trim()
        }
      };

      return { newClient };
    }
  }

  createSale(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.selectedWarehouseId == null) {
      this.errorMessage = 'Выберите склад';
      return;
    }

    const clientInfo = this.validateClient();
    if (!clientInfo) {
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

    const items: SaleItemRequest[] = this.warehouseDrugSelections
      .filter(row =>
        row.quantityToSell && row.quantityToSell > 0 &&
        row.salePrice != null && row.salePrice > 0
      )
      .map(row => ({
        drugId: row.warehouseDrug.drugId,
        quantity: row.quantityToSell,
        price: row.salePrice as number
      }));

    if (items.length === 0) {
      this.errorMessage = 'Укажите количество и цену продажи хотя бы для одного препарата';
      return;
    }

    const request: CreateSaleRequest = {
      warehouseId: this.selectedWarehouseId,
      responsibleUserId: responsibleUserId,
      items: items
    };

    if (clientInfo.clientId != null) {
      request.clientId = clientInfo.clientId;
    } else if (clientInfo.newClient) {
      request.newClient = clientInfo.newClient;
    }

    this.isSubmitting = true;

    this.saleService.create(request).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.successMessage = 'Продажа успешно создана';

        // сбрасываем форму
        this.warehouseDrugSelections.forEach(row => {
          row.quantityToSell = 0;
          row.salePrice = row.minSupplierPrice;
        });
        this.updateTotalCost();
      },
      error: () => {
        this.isSubmitting = false;
        this.errorMessage = 'Ошибка при создании продажи';
      }
    });
  }
}
