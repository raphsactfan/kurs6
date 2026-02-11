package app.dto;

import java.math.BigDecimal;

public class SaleItemDto {

    private Integer drugId;
    private Integer quantity;
    private BigDecimal price; // цена продажи за 1 шт

    public Integer getDrugId() {
        return drugId;
    }

    public void setDrugId(Integer drugId) {
        this.drugId = drugId;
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
}
