import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  StatisticsService,
  SalesSummary,
} from '../../core/services/statistics.service';

@Component({
  selector: 'app-sales-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sales-analytics.component.html',
  styleUrls: ['./sales-analytics.component.css']
})
export class SalesAnalyticsComponent implements OnInit {

  summary: SalesSummary | null = null;

  // Фильтры по датам
  startDate: string = '';
  endDate: string = '';

  isLoading: boolean = false;
  errorMessage: string = '';

  constructor(
    private statisticsService: StatisticsService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const today = new Date();
    const end = today.toISOString().slice(0, 10);

    const startDate = new Date();
    startDate.setDate(startDate.getDate() - 29);
    const start = startDate.toISOString().slice(0, 10);

    this.startDate = start;
    this.endDate = end;

    this.loadSummary();
  }

  loadSummary(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.summary = null;

    this.statisticsService.getSalesSummary({
      start: this.startDate,
      end: this.endDate,
      topSize: 10
    }).subscribe({
      next: (data) => {
        this.summary = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Ошибка загрузки аналитики продаж', err);
        this.errorMessage = 'Не удалось загрузить аналитику продаж. Попробуйте позже.';
        this.isLoading = false;
      }
    });
  }

  goBackToMenu(): void {
    this.router.navigate(['/main']);
  }

}
