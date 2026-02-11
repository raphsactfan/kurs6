import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';


@Component({
  selector: 'app-main',
  templateUrl: './main.component.html',
  imports: [CommonModule],
  styleUrls: ['./main.component.css']
})
export class MainComponent implements OnInit {
  login: string = '';
  role: string = '';

  constructor(private router: Router) {}

  ngOnInit() {
    this.login = localStorage.getItem('login') || '';
    this.role = localStorage.getItem('role') || '';
  }

  logout() {
    localStorage.removeItem('login');
    localStorage.removeItem('role');
    localStorage.removeItem('id');
    window.location.href = '/';
  }

  goToCategories() {
    this.router.navigate(['/categories']);
  }

  goToUsers() {
    this.router.navigate(['/users']);
  }

  goToDrugs() {
    this.router.navigate(['/drugs']);
  }


  goToAddresses() {
    this.router.navigate(['/addresses']);
  }

  goToSuppliers() {
    this.router.navigate(['/suppliers']);
  }

  goToWarehouses() {
    this.router.navigate(['/warehouses']);
  }

  goToClients() {
    this.router.navigate(['/clients']);
  }

  goToPrices() {
    this.router.navigate(['/supplier-prices']);
  }

  goToDeliveryCreate() {
    this.router.navigate(['/delivery-create']);
  }

  goToDeliveryHistory() {
    this.router.navigate(['/delivery-history']);
  }

  goToWarehouseSelection() {
    this.router.navigate(['/warehouse-selection']);
  }

  goToSaleCreate() {
    this.router.navigate(['/sale-create']);
  }

  goToSaleHistory() {
    this.router.navigate(['/sale-history']);
  }

  goToSalesAnalytics() {
    this.router.navigate(['/sales-analytics']);
  }

  goToDeliveryAnalytics() {
    this.router.navigate(['/delivery-analytics']);
  }

  goToClientAnalytics() {
    this.router.navigate(['/client-analytics']);
  }

  goToFinancialAnalytics() {
    this.router.navigate(['/financial-analytics']);
  }

  goToSalesReport() {
    this.router.navigate(['/sales-report']);
  }

  goToDeliveryReport() {
    this.router.navigate(['/delivery-report']);
  }

  goToProducts() {
    this.router.navigate(['/products']);
  }

  goToUserOrders() {
    this.router.navigate(['/user-orders']);
  }

  goToProfile() {
    this.router.navigate(['/profile']);
  }

  goToCatalog() {
    this.router.navigate(['/catalog']);
  }

  goToOrders() {
    this.router.navigate(['/orders']);
  }

  goToStatistics() {
    this.router.navigate(['/statistics']);
  }

  goToReports() {
    this.router.navigate(['/reports']);
  }

}
