import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Supplier } from './supplier.service';
import { Drug } from './drug.service';

export interface SupplierDrugId {
  supplierId: number;
  drugId: number;
}

export interface SupplierDrug {
  id: SupplierDrugId;
  supplier: Supplier;
  drug: Drug;
  price: number;
}

export interface SupplierDrugRequest {
  supplierId: number;
  drugId: number;
  price: number;
}

@Injectable({
  providedIn: 'root'
})
export class SupplierDrugService {

  private baseUrl = 'http://localhost:8080/api/supplier-drugs';

  constructor(private http: HttpClient) {}

  // Все записи
  getAll(): Observable<SupplierDrug[]> {
    return this.http.get<SupplierDrug[]>(this.baseUrl);
  }

  // Все препараты с ценами для конкретного поставщика
  getBySupplier(supplierId: number): Observable<SupplierDrug[]> {
    return this.http.get<SupplierDrug[]>(`${this.baseUrl}/supplier/${supplierId}`);
  }

  // Создать запись
  create(request: SupplierDrugRequest): Observable<SupplierDrug> {
    return this.http.post<SupplierDrug>(this.baseUrl, request);
  }

  // Обновить цену
  updatePrice(supplierId: number, drugId: number, price: number): Observable<SupplierDrug> {
    const body: SupplierDrugRequest = { supplierId, drugId, price };
    return this.http.put<SupplierDrug>(`${this.baseUrl}/${supplierId}/${drugId}`, body);
  }

  // Удалить запись
  delete(supplierId: number, drugId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${supplierId}/${drugId}`);
  }
}
