import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Supplier } from './supplier.service';
import { Warehouse } from './warehouse.service';
import { Drug } from './drug.service';
import { User } from './user.service';

export interface DrugDeliveryId {
  drugId: number;
  deliveryId: number;
}

export interface DrugDelivery {
  id: DrugDeliveryId;
  drug: Drug;
  price: number;
  quantity: number;
}

export interface Delivery {
  id: number;
  supplier: Supplier;
  warehouse: Warehouse;
  responsibleUser: User;
  deliveryDate: string;
  drugDeliveries: DrugDelivery[];
}

// История поставки
export interface DeliveryHistoryDrug {
  drugName: string;
  manufacturer: string;
  price: number;
  quantity: number;
  lineTotal: number
}

// История поставки (общее)
export interface DeliveryHistoryItem {
  id: number;
  deliveryDate: string;
  supplierName: string;
  warehouseName: string;
  responsibleUserLogin: string;
  totalCost: number;
  items: DeliveryHistoryDrug[];
  isDetailsVisible: boolean;
}

export interface DeliveryItemRequest {
  drugId: number;
  quantity: number;
}

export interface CreateDeliveryRequest {
  supplierId: number;
  warehouseId: number;
  responsibleUserId: number;
  items: DeliveryItemRequest[];
}

@Injectable({
  providedIn: 'root'
})
export class DeliveryService {

  private readonly baseUrl = 'http://localhost:8080/api/deliveries';

  constructor(private http: HttpClient) {}

  // Создать новую поставку
  create(request: CreateDeliveryRequest): Observable<Delivery> {
    return this.http.post<Delivery>(this.baseUrl, request);
  }

  // Получить все поставки (история)
  getHistory(): Observable<DeliveryHistoryItem[]> {
    return this.http.get<DeliveryHistoryItem[]>(this.baseUrl);
  }

  // Получить одну поставку по id
  getById(id: number): Observable<Delivery> {
    return this.http.get<Delivery>(`${this.baseUrl}/${id}`);
  }

  // Удалить поставку
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
