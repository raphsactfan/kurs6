import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { MainComponent } from './features/main/main.component';
import { AuthGuard } from '@app/core/guards/auth.guard';
import { AdminGuard } from '@app/core/guards/admin.guard';
import { ManagerGuard } from '@app/core/guards/manager.guard';
import { AnalystGuard } from '@app/core/guards/analyst.guard';
import { UsersComponent } from './features/users/users.component';
import { AddressesComponent } from './features/addresses/addresses.component';
import { SuppliersComponent } from './features/suppliers/suppliers.component';
import { ProfileComponent } from './features/profile/profile.component';
import { DrugsComponent } from './features/drugs/drugs.component';
import { WarehousesComponent } from './features/warehouses/warehouses.component';
import { ClientsComponent } from './features/clients/clients.component';
import { SupplierPricesComponent } from './features/supplier-prices/supplier-prices.component';
import { DeliveryCreateComponent } from './features/delivery-create/delivery-create.component';
import { DeliveryHistoryComponent } from './features/delivery-history/delivery-history.component';
import { WarehouseSelectionComponent } from './features/warehouse-selection/warehouse-selection.component';
import { SaleCreateComponent } from './features/sale-create/sale-create.component';
import { SaleHistoryComponent } from './features/sale-history/sale-history.component';
import { SalesAnalyticsComponent } from './features/sales-analytics/sales-analytics.component';
import { DeliveryAnalyticsComponent } from './features/delivery-analytics/delivery-analytics.component';
import { ClientAnalyticsComponent } from './features/client-analytics/client-analytics.component';
import { FinancialAnalyticsComponent } from './features/financial-analytics/financial-analytics.component';
import { SalesReportComponent } from './features/sales-report/sales-report.component';
import { DeliveryReportComponent } from './features/delivery-report/delivery-report.component';


const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },  // Перенаправление на home
  { path: 'home', component: HomeComponent },  // Маршрут для HomeComponent
  { path: 'main', component: MainComponent, canActivate: [AuthGuard] },
  { path: 'drugs', component: DrugsComponent, canActivate: [ManagerGuard] },
  { path: 'users', component: UsersComponent, canActivate: [AdminGuard] },
  { path: 'addresses', component: AddressesComponent, canActivate: [ManagerGuard] },
  { path: 'suppliers', component: SuppliersComponent, canActivate: [ManagerGuard] },
  { path: 'warehouses', component: WarehousesComponent, canActivate: [ManagerGuard] },
  { path: 'clients', component: ClientsComponent, canActivate: [ManagerGuard] },
  { path: 'supplier-prices', component: SupplierPricesComponent, canActivate: [ManagerGuard] },
  { path: 'delivery-create', component: DeliveryCreateComponent, canActivate: [ManagerGuard] },
  { path: 'delivery-history', component: DeliveryHistoryComponent, canActivate: [ManagerGuard] },
  { path: 'warehouse-selection', component: WarehouseSelectionComponent, canActivate: [AuthGuard] },
  { path: 'sale-create', component: SaleCreateComponent, canActivate: [ManagerGuard] },
  { path: 'sale-history', component: SaleHistoryComponent, canActivate: [ManagerGuard] },
  { path: 'sales-analytics', component: SalesAnalyticsComponent, canActivate: [AnalystGuard] },
  { path: 'delivery-analytics', component: DeliveryAnalyticsComponent, canActivate: [AnalystGuard] },
  { path: 'client-analytics', component: ClientAnalyticsComponent, canActivate: [AnalystGuard] },
  { path: 'financial-analytics', component: FinancialAnalyticsComponent, canActivate: [AnalystGuard] },
  { path: 'sales-report', component: SalesReportComponent, canActivate: [AnalystGuard] },
  { path: 'delivery-report', component: DeliveryReportComponent, canActivate: [AnalystGuard] },
  { path: 'profile', component: ProfileComponent, canActivate: [AuthGuard] }

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],  // Подключаем маршруты
  exports: [RouterModule]  // Экспортируем маршруты для использования в других модулях
})
export class AppRoutingModule {}
