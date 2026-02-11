package app.dto;

import java.math.BigDecimal;
import java.util.List;

public class ClientAnalyticsSummaryDto {

    // Сколько уникальных клиентов совершили покупки в период
    private Long uniqueClientsCount;

    // Новые клиенты (первый заказ в выбранном периоде)
    private Long newClients;

    // Постоянные клиенты (были покупки до начала периода и в периоде)
    private Long returningClients;

    // Среднее количество покупок на одного клиента за период
    private BigDecimal averagePurchasesPerClient;

    // Средний чек на одного клиента (выручка / число клиентов)
    private BigDecimal averageCheckPerClient;

    // Динамика привлечения новых клиентов (для линейного графика)
    private List<DailyNewClientsDto> dailyNewClients;

    // топ клиенты по выручке
    private List<ClientTopDto> topClients;

    public ClientAnalyticsSummaryDto() {
    }

    public Long getUniqueClientsCount() {
        return uniqueClientsCount;
    }

    public void setUniqueClientsCount(Long uniqueClientsCount) {
        this.uniqueClientsCount = uniqueClientsCount;
    }

    public Long getNewClients() {
        return newClients;
    }

    public void setNewClients(Long newClients) {
        this.newClients = newClients;
    }

    public Long getReturningClients() {
        return returningClients;
    }

    public void setReturningClients(Long returningClients) {
        this.returningClients = returningClients;
    }

    public BigDecimal getAveragePurchasesPerClient() {
        return averagePurchasesPerClient;
    }

    public void setAveragePurchasesPerClient(BigDecimal averagePurchasesPerClient) {
        this.averagePurchasesPerClient = averagePurchasesPerClient;
    }

    public BigDecimal getAverageCheckPerClient() {
        return averageCheckPerClient;
    }

    public void setAverageCheckPerClient(BigDecimal averageCheckPerClient) {
        this.averageCheckPerClient = averageCheckPerClient;
    }

    public List<DailyNewClientsDto> getDailyNewClients() {
        return dailyNewClients;
    }

    public void setDailyNewClients(List<DailyNewClientsDto> dailyNewClients) {
        this.dailyNewClients = dailyNewClients;
    }

    public List<ClientTopDto> getTopClients() {
        return topClients;
    }

    public void setTopClients(List<ClientTopDto> topClients) {
        this.topClients = topClients;
    }
}
