import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

import { SaleService, SaleHistoryItem } from '../../core/services/sale.service';

@Component({
  selector: 'app-sale-history',
  standalone: true,
  templateUrl: './sale-history.component.html',
  styleUrls: ['./sale-history.component.css'],
  imports: [CommonModule, FormsModule]
})
export class SaleHistoryComponent implements OnInit {

  sales: SaleHistoryItem[] = [];
  isLoading = true;
  errorMessage = '';

  fromDate: string | null = null;
  toDate: string | null = null;

  constructor(
    private saleService: SaleService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadSaleHistory();
  }

  // Загружаем историю продаж
  loadSaleHistory(): void {
    this.saleService.getHistory().subscribe({
      next: (data) => {
        this.sales = data.map(sale => ({
          ...sale,
          isDetailsVisible: false
        }));
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Ошибка при загрузке истории продаж';
        this.isLoading = false;
      }
    });
  }

  // отфильтрованный список продаж по диапазону дат
  get filteredSales(): SaleHistoryItem[] {
    if (!this.fromDate && !this.toDate) {
      return this.sales;
    }

    const from = this.fromDate ? new Date(this.fromDate) : null;
    const to = this.toDate ? new Date(this.toDate) : null;

    return this.sales.filter(sale => {
      const d = new Date(sale.saleDate);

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

  // Переключение видимости деталей продажи
  toggleDetails(saleId: number): void {
    const sale = this.sales.find(s => s.id === saleId);
    if (sale) {
      sale.isDetailsVisible = !sale.isDetailsVisible;
    }
  }

  // Переход на главную
  goToMain(): void {
    this.router.navigate(['/main']);
  }

  exportToExcel(): void {
    const source = this.filteredSales;
    if (!source || source.length === 0) {
      return;
    }

    const header = [
      'ID продажи',
      'Дата продажи',
      'Клиент',
      'Склад',
      'Ответственный',
      'Препарат',
      'Производитель',
      'Цена за ед.',
      'Количество',
      'Сумма по строке',
      'Итоговая сумма продажи'
    ];

    const rows: string[] = [];
    rows.push(header.join(';'));

    source.forEach(sale => {
      sale.items.forEach(item => {
        const row = [
          sale.id,
          new Date(sale.saleDate).toLocaleDateString('ru-RU'),
          sale.clientName,
          sale.warehouseName,
          sale.responsibleUserLogin,
          item.drugName,
          item.manufacturer,
          item.price.toString().replace('.', ','),
          item.quantity,
          item.lineTotal.toString().replace('.', ','),
          sale.totalCost.toString().replace('.', ',')
        ];
        rows.push(row.join(';'));
      });
    });

    const csvContent = '\uFEFF' + rows.join('\r\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.href = url;
    a.download = `sale_history_${new Date().toISOString().slice(0,10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  // Печать одной продажи в PDF
  printSale(sale: SaleHistoryItem): void {
    const doc = new jsPDF();

    doc.setFont('Times', 'normal');

    doc.setFontSize(16);
    doc.text('Отчёт по продаже', 14, 20);

    doc.setFontSize(12);
    const saleDate = new Date(sale.saleDate).toLocaleDateString('ru-RU');

    const infoLines = [
      `ID продажи: ${sale.id}`,
      `Дата продажи: ${saleDate}`,
      `Клиент: ${sale.clientName}`,
      `Склад: ${sale.warehouseName}`,
      `Ответственный: ${sale.responsibleUserLogin}`,
    ];

    let y = 30;
    infoLines.forEach(line => {
      doc.text(line, 14, y);
      y += 7;
    });

    const tableBody = sale.items.map(item => ([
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
      `Итоговая сумма продажи: ${sale.totalCost.toFixed(2)} BYN`,
      14,
      finalY + 10
    );

    doc.save(`sale_${sale.id}.pdf`);
  }
}
