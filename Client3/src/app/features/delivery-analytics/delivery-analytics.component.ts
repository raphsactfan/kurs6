import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  StatisticsService,
  DeliverySummary
} from '../../core/services/statistics.service';

@Component({
  selector: 'app-delivery-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './delivery-analytics.component.html',
  styleUrls: ['./delivery-analytics.component.css']
})
export class DeliveryAnalyticsComponent implements OnInit {

  summary: DeliverySummary | null = null;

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

    this.statisticsService.getDeliverySummary({
      start: this.startDate,
      end: this.endDate,
      topSize: 10
    }).subscribe({
      next: (data) => {
        this.summary = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Ошибка загрузки аналитики поставок', err);
        this.errorMessage = 'Не удалось загрузить аналитику поставок. Попробуйте позже.';
        this.isLoading = false;
      }
    });
  }

  goBackToMenu(): void {
    this.router.navigate(['/main']);
  }
}
