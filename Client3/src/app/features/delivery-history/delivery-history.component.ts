import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DeliveryService, DeliveryHistoryItem } from '../../core/services/delivery.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

@Component({
  selector: 'app-delivery-history',
  templateUrl: './delivery-history.component.html',
  styleUrls: ['./delivery-history.component.css'],
  imports: [CommonModule, FormsModule]
})
export class DeliveryHistoryComponent implements OnInit {

  deliveries: DeliveryHistoryItem[] = [];
  isLoading = true;
  errorMessage = '';

  fromDate: string | null = null;
  toDate: string | null = null;

  constructor(
    private deliveryService: DeliveryService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDeliveryHistory();
  }

  loadDeliveryHistory(): void {
    this.deliveryService.getHistory().subscribe({
      next: (data) => {
        this.deliveries = data.map(delivery => ({
          ...delivery,
          isDetailsVisible: false
        }));
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке истории поставок';
        this.isLoading = false;
      }
    });
  }

  get filteredDeliveries(): DeliveryHistoryItem[] {
    if (!this.fromDate && !this.toDate) {
      return this.deliveries;
    }

    const from = this.fromDate ? new Date(this.fromDate) : null;
    const to = this.toDate ? new Date(this.toDate) : null;

    return this.deliveries.filter(delivery => {
      const d = new Date(delivery.deliveryDate);

      if (from && d < from) {
        return false;
      }

      if (to) {
        const toEnd = new Date(to);
        toEnd.setHours(23, 59, 59, 999);
        if (d > toEnd) {
          return false;
        }
      }

      return true;
    });
  }

  clearDateFilter(): void {
    this.fromDate = null;
    this.toDate = null;
  }

  toggleDetails(deliveryId: number): void {
    const delivery = this.deliveries.find(d => d.id === deliveryId);
    if (delivery) {
      delivery.isDetailsVisible = !delivery.isDetailsVisible;
    }
  }

  goToMain(): void {
    this.router.navigate(['/main']);
  }

  exportToExcel(): void {
    const source = this.filteredDeliveries;
    if (!source || source.length === 0) {
      return;
    }

    const header = [
      'ID поставки',
      'Дата поставки',
      'Поставщик',
      'Склад',
      'Ответственный',
      'Препарат',
      'Производитель',
      'Цена за ед.',
      'Количество',
      'Сумма по строке',
      'Итоговая сумма поставки'
    ];

    const rows: string[] = [];
    rows.push(header.join(';'));

    source.forEach(delivery => {
      delivery.items.forEach(item => {
        const row = [
          delivery.id,
          new Date(delivery.deliveryDate).toLocaleDateString('ru-RU'),
          delivery.supplierName,
          delivery.warehouseName,
          delivery.responsibleUserLogin,
          item.drugName,
          item.manufacturer,
          item.price.toString().replace('.', ','),
          item.quantity,
          item.lineTotal.toString().replace('.', ','),
          delivery.totalCost.toString().replace('.', ',')
        ];
        rows.push(row.join(';'));
      });
    });

    const csvContent = '\uFEFF' + rows.join('\r\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.href = url;
    a.download = `delivery_history_${new Date().toISOString().slice(0,10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  printDelivery(delivery: DeliveryHistoryItem): void {
    const doc = new jsPDF();

    doc.setFontSize(16);
    doc.text('Отчёт по поставке', 14, 20);

    doc.setFontSize(12);
    const date = new Date(delivery.deliveryDate).toLocaleDateString('ru-RU');

    const infoLines = [
      `ID поставки: ${delivery.id}`,
      `Дата поставки: ${date}`,
      `Поставщик: ${delivery.supplierName}`,
      `Склад: ${delivery.warehouseName}`,
      `Ответственный: ${delivery.responsibleUserLogin}`,
    ];

    let y = 30;
    infoLines.forEach(line => {
      doc.text(line, 14, y);
      y += 7;
    });

    const tableBody = delivery.items.map(item => ([
      item.drugName,
      item.manufacturer,
      item.price.toFixed(2),
      item.quantity.toString(),
      item.lineTotal.toFixed(2)
    ]));

    autoTable(doc, {
      startY: y + 4,
      head: [[
        'Препарат',
        'Производитель',
        'Цена за ед.',
        'Кол-во',
        'Сумма'
      ]],
      body: tableBody,
      styles: { fontSize: 10 }
    });

    const finalY = (doc as any).lastAutoTable.finalY || (y + 20);
    doc.setFontSize(12);
    doc.text(
      `Итоговая сумма поставки: ${delivery.totalCost.toFixed(2)} BYN`,
      14,
      finalY + 10
    );

    doc.save(`delivery_${delivery.id}.pdf`);
  }
}
