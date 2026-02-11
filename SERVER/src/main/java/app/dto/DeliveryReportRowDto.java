package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DeliveryReportRowDto {

    private Integer deliveryId;
    private LocalDate deliveryDate;
    private String supplierName;
    private String warehouseName;
    private String drugName;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal total;

    public DeliveryReportRowDto() {}

    public DeliveryReportRowDto(Integer deliveryId,
                                LocalDate deliveryDate,
                                String supplierName,
                                String warehouseName,
                                String drugName,
                                Integer quantity,
                                BigDecimal price,
                                BigDecimal total) {
        this.deliveryId = deliveryId;
        this.deliveryDate = deliveryDate;
        this.supplierName = supplierName;
        this.warehouseName = warehouseName;
        this.drugName = drugName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
    }

    public Integer getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Integer deliveryId) {
        this.deliveryId = deliveryId;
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
