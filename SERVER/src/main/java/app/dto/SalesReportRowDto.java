package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SalesReportRowDto {

    private Integer saleId;
    private LocalDate saleDate;
    private String clientName;
    private String warehouseName;
    private String drugName;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal total;

    public SalesReportRowDto() {}

    public SalesReportRowDto(Integer saleId,
                             LocalDate saleDate,
                             String clientName,
                             String warehouseName,
                             String drugName,
                             Integer quantity,
                             BigDecimal price,
                             BigDecimal total) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.clientName = clientName;
        this.warehouseName = warehouseName;
        this.drugName = drugName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
    }

    public Integer getSaleId() {
        return saleId;
    }

    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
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

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
