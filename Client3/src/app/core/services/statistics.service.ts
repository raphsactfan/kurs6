import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/statistics';

// ПРОДАЖИ

export interface DailyRevenue {
  date: string;
  revenue: number;
}

export interface TopProduct {
  drugName: string;
  totalQuantity: number;
}

export interface SalesSummary {
  totalRevenue: number;
  salesCount: number;
  averageCheck: number;
  dailyRevenue: DailyRevenue[];
  topProducts: TopProduct[];
}

// ПОСТАВКИ

export interface DeliveryDailyCost {
  date: string;
  totalCost: number;
}

export interface TopDeliveredDrug {
  drugName: string;
  totalQuantity: number;
}

export interface DeliverySummary {
  totalCost: number;
  deliveriesCount: number;
  averageDeliveryCost: number;
  dailyCost: DeliveryDailyCost[];
  topDeliveredDrugs: TopDeliveredDrug[];
}

// КЛИЕНТЫ

export interface DailyNewClients {
  date: string;
  newClients: number;
}

export interface TopClient {
  clientId: number;
  ordersCount: number;
  totalRevenue: number;
  averageCheck: number;
}

export interface ClientAnalyticsSummary {
  uniqueClientsCount: number;
  newClients: number;
  returningClients: number;
  averagePurchasesPerClient: number;
  averageCheckPerClient: number;
  dailyNewClients: DailyNewClients[];
  topClients: TopClient[];
}

@Injectable({
  providedIn: 'root'
})
export class StatisticsService {

  constructor(private http: HttpClient) {}

  private buildParams(options?: { start?: Date | string; end?: Date | string; topSize?: number; }): HttpParams {
    let params = new HttpParams();

    if (options?.start) {
      const startStr = options.start instanceof Date
        ? options.start.toISOString().slice(0, 10)
        : options.start;
      params = params.set('start', startStr);
    }

    if (options?.end) {
      const endStr = options.end instanceof Date
        ? options.end.toISOString().slice(0, 10)
        : options.end;
      params = params.set('end', endStr);
    }

    if (options?.topSize != null) {
      params = params.set('topSize', options.topSize.toString());
    }

    return params;
  }

  getSalesSummary(options?: {
    start?: Date | string;
    end?: Date | string;
    topSize?: number;
  }): Observable<SalesSummary> {
    const params = this.buildParams(options);
    return this.http.get<SalesSummary>(`${API_URL}/sales/summary`, { params });
  }

  getDeliverySummary(options?: {
    start?: Date | string;
    end?: Date | string;
    topSize?: number;
  }): Observable<DeliverySummary> {
    const params = this.buildParams(options);
    return this.http.get<DeliverySummary>(`${API_URL}/deliveries/summary`, { params });
  }

  getClientAnalytics(options?: {
    start?: Date | string;
    end?: Date | string;
    topSize?: number;
  }): Observable<ClientAnalyticsSummary> {
    const params = this.buildParams(options);
    return this.http.get<ClientAnalyticsSummary>(`${API_URL}/clients/summary`, { params });
  }
}
