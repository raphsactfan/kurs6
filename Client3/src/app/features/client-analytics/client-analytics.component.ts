import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  StatisticsService,
  ClientAnalyticsSummary
} from '../../core/services/statistics.service';

@Component({
  selector: 'app-client-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './client-analytics.component.html',
  styleUrls: ['./client-analytics.component.css']
})
export class ClientAnalyticsComponent implements OnInit {

  summary: ClientAnalyticsSummary | null = null;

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

    this.statisticsService.getClientAnalytics({
      start: this.startDate,
      end: this.endDate,
      topSize: 10
    }).subscribe({
      next: (data) => {
        this.summary = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Ошибка загрузки аналитики клиентов', err);
        this.errorMessage = 'Не удалось загрузить аналитику клиентов. Попробуйте позже.';
        this.isLoading = false;
      }
    });
  }

  goBackToMenu(): void {
    this.router.navigate(['/main']);
  }
}
