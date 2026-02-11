package app.dto;

import java.math.BigDecimal;

public class ClientTopDto {

    private Integer clientId;
    private Long ordersCount;
    private BigDecimal totalRevenue;
    private BigDecimal averageCheck;

    public ClientTopDto() {
    }

    public ClientTopDto(Integer clientId, Long ordersCount, BigDecimal totalRevenue, BigDecimal averageCheck) {
        this.clientId = clientId;
        this.ordersCount = ordersCount;
        this.totalRevenue = totalRevenue;
        this.averageCheck = averageCheck;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Long getOrdersCount() {
        return ordersCount;
    }

    public void setOrdersCount(Long ordersCount) {
        this.ordersCount = ordersCount;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getAverageCheck() {
        return averageCheck;
    }

    public void setAverageCheck(BigDecimal averageCheck) {
        this.averageCheck = averageCheck;
    }
}
