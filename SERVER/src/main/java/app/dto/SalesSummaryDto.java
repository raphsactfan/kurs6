package app.dto;

import java.math.BigDecimal;
import java.util.List;

public class SalesSummaryDto {

    // Общая выручка за период
    private BigDecimal totalRevenue;

    // Количество продаж
    private Long salesCount;

    // Средний чек
    private BigDecimal averageCheck;

    // Дневная динамика выручки
    private List<DailyRevenueDto> dailyRevenue;

    // Топ препаратов по продажам
    private List<TopProductDto> topProducts;

    public SalesSummaryDto() {
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Long getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Long salesCount) {
        this.salesCount = salesCount;
    }

    public BigDecimal getAverageCheck() {
        return averageCheck;
    }

    public void setAverageCheck(BigDecimal averageCheck) {
        this.averageCheck = averageCheck;
    }

    public List<DailyRevenueDto> getDailyRevenue() {
        return dailyRevenue;
    }

    public void setDailyRevenue(List<DailyRevenueDto> dailyRevenue) {
        this.dailyRevenue = dailyRevenue;
    }

    public List<TopProductDto> getTopProducts() {
        return topProducts;
    }

    public void setTopProducts(List<TopProductDto> topProducts) {
        this.topProducts = topProducts;
    }
}
