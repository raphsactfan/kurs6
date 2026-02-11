package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DeliveryHistoryItemDto {

    private Integer id;
    private LocalDate deliveryDate;

    private String supplierName;
    private String warehouseName;
    private String responsibleUserLogin;

    private BigDecimal totalCost;

    private List<DeliveryHistoryDrugDto> items;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getResponsibleUserLogin() {
        return responsibleUserLogin;
    }

    public void setResponsibleUserLogin(String responsibleUserLogin) {
        this.responsibleUserLogin = responsibleUserLogin;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public List<DeliveryHistoryDrugDto> getItems() {
        return items;
    }

    public void setItems(List<DeliveryHistoryDrugDto> items) {
        this.items = items;
    }
}
