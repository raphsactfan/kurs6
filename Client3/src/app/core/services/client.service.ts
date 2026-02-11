import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Address } from './address.service';

export interface Client {
  id: number;
  name: string;
  phone: string;
  address: Address | null;
}

export interface ClientCreate {
  name: string;
  phone: string;
  address: {
    country: string;
    city: string;
    street: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {
  private readonly apiUrl = 'http://localhost:8080/api/clients';

  constructor(private http: HttpClient) {}

  // Получить всех клиентов
  getAll(): Observable<Client[]> {
    return this.http.get<Client[]>(this.apiUrl);
  }

  // Получить одного клиента
  getById(id: number): Observable<Client> {
    return this.http.get<Client>(`${this.apiUrl}/${id}`);
  }

  // Создать клиента
  add(client: ClientCreate): Observable<Client> {
    return this.http.post<Client>(this.apiUrl, client);
  }

  // Обновить клиента
  update(client: Client): Observable<Client> {
    return this.http.put<Client>(`${this.apiUrl}/${client.id}`, client);
  }

  // Удалить клиента
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
