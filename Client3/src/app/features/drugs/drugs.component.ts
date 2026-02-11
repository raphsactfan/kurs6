import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { DrugService, Drug } from '../../core/services/drug.service';

@Component({
  selector: 'app-drugs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './drugs.component.html',
  styleUrls: ['./drugs.component.css']
})
export class DrugsComponent implements OnInit {
  drugs: Drug[] = [];

  // Поиск
  search: string = '';

  // Поле сортировки
  sortBy: string = '';

  // Направление сортировки
  sortDirection: 'asc' | 'desc' = 'asc';

  // Новая запись
  newDrug: Partial<Drug> = {
    name: '',
    manufacturer: '',
    expirationDate: 12
  };

  editingDrug: Drug | null = null;

  role: string = '';

  constructor(
    private drugService: DrugService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role') || '';
    this.loadDrugs();
  }

  get isAdmin(): boolean {
    return this.role === 'admin';
  }

  loadDrugs(): void {
    this.drugService.getAll().subscribe(data => {
      this.drugs = data;
    });
  }

  // Переключение направления сортировки
  toggleSortDirection(): void {
    this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
  }

  // Сортировка и фильтрация
  get filteredDrugs(): Drug[] {
    let result = [...this.drugs];

    const term = this.search.trim().toLowerCase();
    if (term) {
      result = result.filter(d =>
        d.name.toLowerCase().includes(term) ||
        d.manufacturer.toLowerCase().includes(term)
      );
    }

    if (this.sortBy) {
      result.sort((a, b) => {
        let comparison = 0;

        if (this.sortBy === 'name') {
          comparison = a.name.localeCompare(b.name);
        } else if (this.sortBy === 'manufacturer') {
          comparison = a.manufacturer.localeCompare(b.manufacturer);
        } else if (this.sortBy === 'expirationDate') {
          comparison = a.expirationDate - b.expirationDate;
        }

        return this.sortDirection === 'asc'
          ? comparison
          : -comparison;
      });
    }

    return result;
  }

  addDrug(): void {
    if (!this.isAdmin) return;

    const d = this.newDrug;
    const name = (d.name || '').trim();
    const manufacturer = (d.manufacturer || '').trim();
    const months = Number(d.expirationDate ?? 0);

    if (!name || !manufacturer || !months) {
      alert('Все поля должны быть заполнены');
      return;
    }

    if (months <= 0) {
      alert('Срок годности должен быть положительным');
      return;
    }

    this.drugService.add(d).subscribe({
      next: () => {
        this.newDrug = { name: '', manufacturer: '', expirationDate: 12 };
        this.loadDrugs();
      },
      error: err => alert(err.error?.message || 'Ошибка создания')
    });
  }

  editDrug(drug: Drug): void {
    if (!this.isAdmin) return;
    this.editingDrug = { ...drug };
  }

  saveDrug(): void {
    if (!this.isAdmin || !this.editingDrug) return;

    const d = this.editingDrug;
    const name = d.name.trim();
    const manufacturer = d.manufacturer.trim();
    const months = Number(d.expirationDate);

    if (!name || !manufacturer || !months) {
      alert('Все поля должны быть заполнены');
      return;
    }

    if (months <= 0) {
      alert('Срок годности должен быть положительным');
      return;
    }

    this.drugService.update(d).subscribe({
      next: () => {
        this.editingDrug = null;
        this.loadDrugs();
      },
      error: err => alert(err.error?.message || 'Ошибка обновления')
    });
  }

  deleteDrug(id: number): void {
    if (!this.isAdmin) return;

    if (confirm('Удалить препарат?')) {
      this.drugService.delete(id).subscribe(() => this.loadDrugs());
    }
  }

  cancelEdit(): void {
    this.editingDrug = null;
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  applyFilters(): void {
    this.loadDrugs();
  }

  formatMonths(value: number): string {
    const n = Math.abs(Math.trunc(value));
    const lastTwo = n % 100;
    const last = n % 10;

    let word = 'месяцев';
    if (lastTwo < 11 || lastTwo > 14) {
      if (last === 1) word = 'месяц';
      else if (last >= 2 && last <= 4) word = 'месяца';
    }

    return `${n} ${word}`;
  }
}
