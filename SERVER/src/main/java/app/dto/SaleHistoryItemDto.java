package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SaleHistoryItemDto {

    private Integer id;
    private LocalDate saleDate;
    private String clientName;
    private String warehouseName;
    private String responsibleUserLogin;
    private List<SaleHistoryDrugDto> items;
    private BigDecimal totalCost;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDate saleDate) {
        this.saleDate = saleDate;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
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

    public List<SaleHistoryDrugDto> getItems() {
        return items;
    }

    public void setItems(List<SaleHistoryDrugDto> items) {
        this.items = items;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}
