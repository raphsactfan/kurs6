import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  ReportService,
  DeliveryReportRow
} from '../../core/services/report.service';

@Component({
  selector: 'app-delivery-report',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './delivery-report.component.html',
  styleUrls: ['./delivery-report.component.css']
})
export class DeliveryReportComponent {

  startDate = '';
  endDate = '';

  isLoading = false;
  errorMessage = '';
  successMessage = '';

  previewRows: DeliveryReportRow[] = [];

  constructor(
    private reportService: ReportService,
    private router: Router
  ) {
    const today = new Date();
    this.endDate = today.toISOString().slice(0, 10);

    const start = new Date();
    start.setDate(today.getDate() - 29);
    this.startDate = start.toISOString().slice(0, 10);
  }

  loadPreview(): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.previewRows = [];

    if (!this.startDate || !this.endDate) {
      this.errorMessage = 'Укажите дату начала и дату конца.';
      return;
    }

    this.isLoading = true;

    this.reportService.getDeliveryReportPreview(this.startDate, this.endDate)
      .subscribe({
        next: (rows) => {
          this.previewRows = rows;
          this.isLoading = false;
          if (!rows.length) {
            this.successMessage = 'За выбранный период нет данных по поставкам.';
          }
        },
        error: (err) => {
          console.error('Ошибка загрузки превью отчёта по поставкам', err);
          this.errorMessage = 'Не удалось загрузить данные отчёта. Попробуйте позже.';
          this.isLoading = false;
        }
      });
  }

  downloadReport(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.startDate || !this.endDate) {
      this.errorMessage = 'Укажите дату начала и дату конца.';
      return;
    }

    this.isLoading = true;

    this.reportService.downloadDeliveryReport(this.startDate, this.endDate)
      .subscribe({
        next: (blob) => {
          const fileName = `delivery-report_${this.startDate}_to_${this.endDate}.xlsx`;
          this.saveFile(blob, fileName);
          this.isLoading = false;
          this.successMessage = 'Отчёт по поставкам успешно скачан.';
        },
        error: (err) => {
          console.error('Ошибка скачивания отчёта по поставкам', err);
          this.errorMessage = 'Не удалось сформировать отчёт. Попробуйте позже.';
          this.isLoading = false;
        }
      });
  }

  private saveFile(blob: Blob, fileName: string): void {
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName;
    a.click();
    window.URL.revokeObjectURL(url);
  }

  goBackToMenu(): void {
    this.router.navigate(['/main']);
  }
}
