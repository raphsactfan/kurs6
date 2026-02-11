import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/reports';

export interface SalesReportRow {
  saleId: number;
  saleDate: string;
  clientName: string;
  warehouseName: string;
  drugName: string;
  quantity: number;
  price: number;
  total: number;
}

export interface DeliveryReportRow {
  deliveryId: number;
  deliveryDate: string;
  supplierName: string;
  warehouseName: string;
  drugName: string;
  quantity: number;
  price: number;
  total: number;
}

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  constructor(private http: HttpClient) {}

  private buildParams(start: string, end: string): HttpParams {
    return new HttpParams()
      .set('start', start)
      .set('end', end);
  }

  getSalesReportPreview(start: string, end: string): Observable<SalesReportRow[]> {
    const params = this.buildParams(start, end);
    return this.http.get<SalesReportRow[]>(`${API_URL}/sales/preview`, { params });
  }

  getDeliveryReportPreview(start: string, end: string): Observable<DeliveryReportRow[]> {
    const params = this.buildParams(start, end);
    return this.http.get<DeliveryReportRow[]>(`${API_URL}/deliveries/preview`, { params });
  }

  downloadSalesReport(start: string, end: string): Observable<Blob> {
    const params = this.buildParams(start, end);
    return this.http.get(`${API_URL}/sales`, {
      params,
      responseType: 'blob'
    });
  }

  downloadDeliveryReport(start: string, end: string): Observable<Blob> {
    const params = this.buildParams(start, end);
    return this.http.get(`${API_URL}/deliveries`, {
      params,
      responseType: 'blob'
    });
  }
}
