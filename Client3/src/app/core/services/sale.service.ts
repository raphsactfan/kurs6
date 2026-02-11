import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Client } from './client.service';
import { Warehouse } from './warehouse.service';
import { Drug } from './drug.service';
import { User } from './user.service';

export interface DrugSaleId {
  saleId: number;
  drugId: number;
}

export interface DrugSale {
  id: DrugSaleId;
  drug: Drug;
  price: number;
  quantity: number;
}

export interface Sale {
  id: number;
  client: Client;
  warehouse: Warehouse;
  responsibleUser: User;
  saleDate: string;
  drugSales: DrugSale[];
}

export interface SaleHistoryDrug {
  drugName: string;
  manufacturer: string;
  price: number;
  quantity: number;
  lineTotal: number;
}

export interface SaleHistoryItem {
  id: number;
  saleDate: string;
  clientName: string;
  warehouseName: string;
  responsibleUserLogin: string;
  totalCost: number;
  items: SaleHistoryDrug[];

  isDetailsVisible?: boolean;
}

// Адрес нового клиента
export interface NewClientAddress {
  country: string;
  city: string;
  street: string;
}

// Новый клиент
export interface NewClient {
  name: string;
  phone: string;
  address: NewClientAddress;
}

// Одна позиция в продаже
export interface SaleItemRequest {
  drugId: number;
  quantity: number;
  price: number;
}

// Запрос на создание продажи
export interface CreateSaleRequest {
  clientId?: number;
  newClient?: NewClient;

  warehouseId: number;
  responsibleUserId: number;

  items: SaleItemRequest[];
}

@Injectable({
  providedIn: 'root'
})
export class SaleService {

  private readonly baseUrl = 'http://localhost:8080/api/sales';

  constructor(private http: HttpClient) {}

  create(request: CreateSaleRequest): Observable<void> {
    return this.http.post<void>(this.baseUrl, request);
  }

  getHistory(): Observable<SaleHistoryItem[]> {
    return this.http.get<SaleHistoryItem[]>(this.baseUrl);
  }
}
