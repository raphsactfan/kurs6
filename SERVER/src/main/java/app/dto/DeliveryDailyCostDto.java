package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DeliveryDailyCostDto {

    private LocalDate date;
    private BigDecimal totalCost;

    public DeliveryDailyCostDto() {
    }

    public DeliveryDailyCostDto(LocalDate date, BigDecimal totalCost) {
        this.date = date;
        this.totalCost = totalCost;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}
