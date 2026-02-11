import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Address } from './address.service';

export interface Warehouse {
  id: number;
  name: string;
  address: Address | null;
}

// Тип для создания склада: адрес без id
export interface WarehouseCreate {
  name: string;
  address: {
    country: string;
    city: string;
    street: string;
  };
}

export interface WarehouseDrug {
  drugId: number;
  drugName: string;
  manufacturer: string;
  quantity: number;
  lineTotal: number; // сумма
}

@Injectable({
  providedIn: 'root'
})
export class WarehouseService {
  private readonly apiUrl = 'http://localhost:8080/api/warehouses';

  constructor(private http: HttpClient) {}

  // Получить все склады
  getAll(): Observable<Warehouse[]> {
    return this.http.get<Warehouse[]>(this.apiUrl);
  }

  // Получить один склад
  getById(id: number): Observable<Warehouse> {
    return this.http.get<Warehouse>(`${this.apiUrl}/${id}`);
  }

  // Получить препараты на складе
  getWarehouseDrugs(warehouseId: number): Observable<WarehouseDrug[]> {
    return this.http.get<WarehouseDrug[]>(`${this.apiUrl}/${warehouseId}/drugs`);
  }

  // Создать склад
  add(warehouse: WarehouseCreate): Observable<Warehouse> {
    return this.http.post<Warehouse>(this.apiUrl, warehouse);
  }

  // Обновить склад
  update(warehouse: Warehouse): Observable<Warehouse> {
    return this.http.put<Warehouse>(`${this.apiUrl}/${warehouse.id}`, warehouse);
  }

  // Удалить склад
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
