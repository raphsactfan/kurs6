import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Drug {
  id: number;
  name: string;
  manufacturer: string;
  expirationDate: number;
}

@Injectable({
  providedIn: 'root'
})
export class DrugService {

  private baseUrl = 'http://localhost:8080/api/drugs';

  constructor(private http: HttpClient) {}

  // Получить все препараты
  getAll(): Observable<Drug[]> {
    return this.http.get<Drug[]>(this.baseUrl);
  }

  // Добавить новый препарат
  add(drug: Partial<Drug>): Observable<Drug> {
    return this.http.post<Drug>(this.baseUrl, drug);
  }

  // Обновить препарат
  update(drug: Drug): Observable<Drug> {
    return this.http.put<Drug>(`${this.baseUrl}/${drug.id}`, drug);
  }

  // Удалить препарат
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
