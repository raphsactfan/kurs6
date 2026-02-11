import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Address {
  id: number;
  country: string;
  city: string;
  street: string;
}

@Injectable({
  providedIn: 'root'
})
export class AddressService {

  private readonly apiUrl = 'http://localhost:8080/api/addresses';

  constructor(private http: HttpClient) {}

  // Получить все адреса
  getAll(): Observable<Address[]> {
    return this.http.get<Address[]>(this.apiUrl);
  }

  // Получить один адрес
  getById(id: number): Observable<Address> {
    return this.http.get<Address>(`${this.apiUrl}/${id}`);
  }

  // Обновить адрес
  update(id: number, data: Partial<Address>): Observable<Address> {
    return this.http.put<Address>(`${this.apiUrl}/${id}`, data);
  }

  // Удалить адрес
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
