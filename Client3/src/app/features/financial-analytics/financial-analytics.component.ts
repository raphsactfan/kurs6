import {
  Component,
  OnInit,
  AfterViewInit,
  AfterViewChecked,
  ViewChild,
  ElementRef,
  ChangeDetectorRef,
  OnDestroy
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  StatisticsService,
  SalesSummary,
  DeliverySummary,
  ClientAnalyticsSummary
} from '../../core/services/statistics.service';
import { forkJoin } from 'rxjs';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

interface DailyFinanceRow {
  date: string;
  revenue: number;
  cost: number;
  profit: number;
}

@Component({
  selector: 'app-financial-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './financial-analytics.component.html',
  styleUrls: ['./financial-analytics.component.css']
})
export class FinancialAnalyticsComponent
  implements OnInit, AfterViewInit, AfterViewChecked, OnDestroy
{
  // Даты
  startDate = '';
  endDate = '';

  // Состояние
  isLoading = false;
  errorMessage = '';

  // KPI
  grossRevenue = 0;
  cogs = 0;
  grossProfit = 0;
  grossMarginPercent = 0;
  avgRevenuePerClient = 0;
  ltv = 0;

  // Данные по дням
  dailyFinance: DailyFinanceRow[] = [];

  // График
  @ViewChild('revenueProfitCanvas', { static: false })
  canvas!: ElementRef<HTMLCanvasElement>;

  private chart: any = null;
  private shouldRenderChart = false;

  constructor(
    private statisticsService: StatisticsService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const today = new Date();
    this.endDate = today.toISOString().slice(0, 10);

    const start = new Date();
    start.setDate(today.getDate() - 29);
    this.startDate = start.toISOString().slice(0, 10);

    this.loadFinance();
  }

  ngAfterViewInit(): void {
  }

  ngAfterViewChecked(): void {
    if (this.shouldRenderChart) {
      this.renderChart();
    }
  }

  loadFinance(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.shouldRenderChart = false;

    const sales$ = this.statisticsService.getSalesSummary({
      start: this.startDate,
      end: this.endDate
    });
    const deliveries$ = this.statisticsService.getDeliverySummary({
      start: this.startDate,
      end: this.endDate
    });
    const clients$ = this.statisticsService.getClientAnalytics({
      start: this.startDate,
      end: this.endDate
    });

    forkJoin<[SalesSummary, DeliverySummary, ClientAnalyticsSummary]>([
      sales$,
      deliveries$,
      clients$
    ]).subscribe({
      next: ([sales, deliveries, clients]) => {
        this.calculateKpis(sales, deliveries, clients);
        this.calculateDailyFinance(sales, deliveries);

        this.shouldRenderChart = true;
        this.cdr.detectChanges();

        this.isLoading = false;
      },
      error: (err) => {
        console.error('Ошибка загрузки аналитики', err);
        this.errorMessage = 'Не удалось загрузить данные. Попробуйте позже.';
        this.isLoading = false;
      }
    });
  }

  private calculateKpis(
    sales: SalesSummary,
    deliveries: DeliverySummary,
    clients: ClientAnalyticsSummary
  ): void {
    this.grossRevenue = sales.totalRevenue || 0;
    this.cogs = deliveries.totalCost || 0;
    this.grossProfit = this.grossRevenue - this.cogs;

    this.grossMarginPercent = this.grossRevenue > 0
      ? Number((this.grossProfit / this.grossRevenue * 100).toFixed(2))
      : 0;

    const uniqueClients = clients.uniqueClientsCount || 0;
    this.avgRevenuePerClient = uniqueClients > 0
      ? Number((this.grossRevenue / uniqueClients).toFixed(2))
      : 0;

    this.ltv = clients.averageCheckPerClient || 0;
  }

  private calculateDailyFinance(
    sales: SalesSummary,
    deliveries: DeliverySummary
  ): void {
    const revenueMap = new Map<string, number>();
    const costMap = new Map<string, number>();

    (sales.dailyRevenue || []).forEach(item =>
      revenueMap.set(item.date, item.revenue || 0)
    );
    (deliveries.dailyCost || []).forEach(item =>
      costMap.set(item.date, item.totalCost || 0)
    );

    const allDates = new Set([...revenueMap.keys(), ...costMap.keys()]);
    const rows: DailyFinanceRow[] = [];

    Array.from(allDates)
      .sort()
      .forEach(date => {
        const revenue = revenueMap.get(date) || 0;
        const cost = costMap.get(date) || 0;
        rows.push({ date, revenue, cost, profit: revenue - cost });
      });

    this.dailyFinance = rows;
  }

  private renderChart(): void {
    if (
      !this.shouldRenderChart ||
      !this.canvas?.nativeElement ||
      this.dailyFinance.length === 0
    ) {
      return;
    }

    const ctx = this.canvas.nativeElement;
    const labels = this.dailyFinance.map(r => r.date);
    const revenueData = this.dailyFinance.map(r => r.revenue);
    const profitData = this.dailyFinance.map(r => r.profit);

    if (this.chart) {
      // обновляем существующий график
      this.chart.data.labels = labels;
      this.chart.data.datasets[0].data = revenueData;
      this.chart.data.datasets[1].data = profitData;
      this.chart.update();
    } else {
      const config: any = {
        type: 'line',
        data: {
          labels,
          datasets: [
            {
              label: 'Выручка',
              data: revenueData,
              borderColor: '#10b981',
              backgroundColor: 'rgba(16, 185, 129, 0.1)',
              tension: 0.3,
              fill: false,
              pointRadius: 4
            },
            {
              label: 'Прибыль',
              data: profitData,
              borderColor: '#3b82f6',
              backgroundColor: 'rgba(59, 130, 246, 0.1)',
              tension: 0.3,
              fill: false,
              pointRadius: 4
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: 'top' as const }
          },
          scales: {
            y: {
              beginAtZero: true,
              ticks: {
                callback: (value: any) => value + ' ₽'
              }
            }
          }
        }
      };

      this.chart = new Chart(ctx, config);
    }

    this.shouldRenderChart = false;
  }

  goBackToMenu(): void {
    this.router.navigate(['/main']);
  }

  ngOnDestroy(): void {
    if (this.chart) {
      this.chart.destroy();
      this.chart = null;
    }
  }
}
