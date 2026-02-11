package app.dto;

import java.math.BigDecimal;
import java.util.List;

public class DeliverySummaryDto {

    // Общая стоимость поставок за период
    private BigDecimal totalCost;

    // Кол-во документов поставки
    private Long deliveriesCount;

    // Средняя стоимость одной поставки
    private BigDecimal averageDeliveryCost;

    // Динамика затрат по дням
    private List<DeliveryDailyCostDto> dailyCost;

    // Топ поставленных препаратов
    private List<TopDeliveredDrugDto> topDeliveredDrugs;

    public DeliverySummaryDto() {
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public Long getDeliveriesCount() {
        return deliveriesCount;
    }

    public void setDeliveriesCount(Long deliveriesCount) {
        this.deliveriesCount = deliveriesCount;
    }

    public BigDecimal getAverageDeliveryCost() {
        return averageDeliveryCost;
    }

    public void setAverageDeliveryCost(BigDecimal averageDeliveryCost) {
        this.averageDeliveryCost = averageDeliveryCost;
    }

    public List<DeliveryDailyCostDto> getDailyCost() {
        return dailyCost;
    }

    public void setDailyCost(List<DeliveryDailyCostDto> dailyCost) {
        this.dailyCost = dailyCost;
    }

    public List<TopDeliveredDrugDto> getTopDeliveredDrugs() {
        return topDeliveredDrugs;
    }

    public void setTopDeliveredDrugs(List<TopDeliveredDrugDto> topDeliveredDrugs) {
        this.topDeliveredDrugs = topDeliveredDrugs;
    }
}
