import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SupplierPricesComponent } from './supplier-prices.component';

describe('SupplierPricesComponent', () => {
  let component: SupplierPricesComponent;
  let fixture: ComponentFixture<SupplierPricesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SupplierPricesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SupplierPricesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
