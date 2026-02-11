import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  ClientService,
  Client,
  ClientCreate
} from '../../core/services/client.service';
import { Address } from '../../core/services/address.service';

@Component({
  selector: 'app-clients',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clients.component.html',
  styleUrls: ['./clients.component.css']
})
export class ClientsComponent implements OnInit {
  clients: Client[] = [];

  // поиск и сортировка на клиенте
  search: string = '';
  sortBy: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  // новая запись
  newClient = {
    name: '',
    phone: '',
    country: '',
    city: '',
    street: ''
  };

  // редактируемый клиент
  editingClient: Client | null = null;

  role: string = '';

  constructor(
    private clientService: ClientService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role') || '';
    this.loadClients();
  }

  get isAdmin(): boolean {
    return this.role === 'admin';
  }

  get isManager(): boolean {
    return this.role === 'manager';
  }

  loadClients(): void {
    this.clientService.getAll().subscribe(data => {
      this.clients = data;
    });
  }

  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  get filteredClients(): Client[] {
    let result = [...this.clients];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(c => {
        const name = c.name.toLowerCase();
        const phone = (c.phone || '').toLowerCase();
        const addrString = this.formatAddress(c).toLowerCase();
        return (
          name.includes(term) ||
          phone.includes(term) ||
          addrString.includes(term)
        );
      });
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let cmp = 0;

        if (this.sortBy === 'name') {
          cmp = a.name.localeCompare(b.name);
        } else if (this.sortBy === 'phone') {
          cmp = (a.phone || '').localeCompare(b.phone || '');
        } else if (this.sortBy === 'city') {
          const aCity = a.address?.city || '';
          const bCity = b.address?.city || '';
          cmp = aCity.localeCompare(bCity);
        }

        return this.sortDirection === 'asc' ? cmp : -cmp;
      });
    }

    return result;
  }

  addClient(): void {
    if (!this.isAdmin) return;

    const c = this.newClient;

    const name = c.name.trim();
    const phone = c.phone.trim();
    const country = c.country.trim();
    const city = c.city.trim();
    const street = c.street.trim();

    if (!name || !phone || !country || !city || !street) {
      alert('Имя клиента, телефон и все поля адреса должны быть заполнены');
      return;
    }

    const payload: ClientCreate = {
      name,
      phone,
      address: {
        country,
        city,
        street
      }
    };

    this.clientService.add(payload).subscribe({
      next: () => {
        this.newClient = {
          name: '',
          phone: '',
          country: '',
          city: '',
          street: ''
        };
        this.loadClients();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при создании клиента');
      }
    });
  }

  editClient(client: Client): void {
    if (!this.isAdmin) return;

    const addr: Address = client.address
      ? { ...client.address }
      : { id: 0, country: '', city: '', street: '' };

    this.editingClient = {
      ...client,
      address: addr
    };
  }

  saveClient(): void {
    if (!this.isAdmin || !this.editingClient) return;

    const c = this.editingClient;

    const name = c.name.trim();
    const phone = (c.phone || '').trim();

    if (!name || !phone) {
      alert('Имя и телефон клиента должны быть заполнены');
      return;
    }

    if (c.address) {
      const country = c.address.country.trim();
      const city = c.address.city.trim();
      const street = c.address.street.trim();

      if (!country || !city || !street) {
        alert('Страна, город и улица должны быть заполнены');
        return;
      }
    }

    this.clientService.update(c).subscribe({
      next: () => {
        this.editingClient = null;
        this.loadClients();
      },
      error: err => {
        alert(err.error?.message || 'Ошибка при обновлении клиента');
      }
    });
  }

  deleteClient(id: number): void {
    if (!this.isAdmin) return;

    if (confirm('Удалить клиента?')) {
      this.clientService.delete(id).subscribe(() => this.loadClients());
    }
  }

  cancelEdit(): void {
    this.editingClient = null;
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  applyFilters(): void {
    this.loadClients();
  }

  formatAddress(c: Client): string {
    if (!c.address) return '-';
    const parts = [c.address.country, c.address.city, c.address.street]
      .filter(p => !!p && p.trim().length > 0);
    return parts.join(', ');
  }
}
