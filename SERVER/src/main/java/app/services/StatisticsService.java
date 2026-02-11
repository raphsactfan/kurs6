package app.services;

import app.dao.DeliveryRepository;
import app.dao.SaleRepository;
import app.dto.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.*;

@Service
public class StatisticsService {

    private final SaleRepository saleRepository;
    private final DeliveryRepository deliveryRepository;

    public StatisticsService(SaleRepository saleRepository,
                             DeliveryRepository deliveryRepository) {
        this.saleRepository = saleRepository;
        this.deliveryRepository = deliveryRepository;
    }

    // --------------------- АНАЛИТИКА ПРОДАЖ ---------------------

    public SalesSummaryDto getSalesSummary(LocalDate start, LocalDate end, int topSize) {
        SalesSummaryDto dto = new SalesSummaryDto();

        BigDecimal totalRevenue = saleRepository.getTotalRevenue(start, end);
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }
        dto.setTotalRevenue(totalRevenue);

        Long salesCount = saleRepository.countBySaleDateBetween(start, end);
        if (salesCount == null) {
            salesCount = 0L;
        }
        dto.setSalesCount(salesCount);

        BigDecimal averageCheck = BigDecimal.ZERO;
        if (salesCount > 0 && totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            averageCheck = totalRevenue
                    .divide(BigDecimal.valueOf(salesCount), 2, RoundingMode.HALF_UP);
        }
        dto.setAverageCheck(averageCheck);

        List<DailyRevenueDto> daily = saleRepository.getDailyRevenue(start, end)
                .stream()
                .map(row -> {
                    LocalDate date = (LocalDate) row[0];
                    BigDecimal revenue = (BigDecimal) row[1];
                    if (revenue == null) {
                        revenue = BigDecimal.ZERO;
                    }
                    return new DailyRevenueDto(date, revenue);
                })
                .collect(Collectors.toList());
        dto.setDailyRevenue(daily);

        List<TopProductDto> topProducts = saleRepository.getTopProducts(PageRequest.of(0, topSize))
                .stream()
                .map(row -> {
                    String drugName = (String) row[0];
                    Long quantity = (Long) row[1];
                    if (quantity == null) {
                        quantity = 0L;
                    }
                    return new TopProductDto(drugName, quantity);
                })
                .collect(Collectors.toList());
        dto.setTopProducts(topProducts);

        return dto;
    }

    // --------------------- АНАЛИТИКА ПОСТАВОК ---------------------

    public DeliverySummaryDto getDeliverySummary(LocalDate start, LocalDate end, int topSize) {
        DeliverySummaryDto dto = new DeliverySummaryDto();

        // Общая стоимость поставок
        BigDecimal totalCost = deliveryRepository.getTotalCost(start, end);
        if (totalCost == null) {
            totalCost = BigDecimal.ZERO;
        }
        dto.setTotalCost(totalCost);

        // Кол-во документов поставки
        Long deliveriesCount = deliveryRepository.countByDeliveryDateBetween(start, end);
        if (deliveriesCount == null) {
            deliveriesCount = 0L;
        }
        dto.setDeliveriesCount(deliveriesCount);

        // Средняя стоимость одной поставки
        BigDecimal averageDeliveryCost = BigDecimal.ZERO;
        if (deliveriesCount > 0 && totalCost.compareTo(BigDecimal.ZERO) > 0) {
            averageDeliveryCost = totalCost
                    .divide(BigDecimal.valueOf(deliveriesCount), 2, RoundingMode.HALF_UP);
        }
        dto.setAverageDeliveryCost(averageDeliveryCost);

        // Динамика стоимости по дням
        List<DeliveryDailyCostDto> dailyCost = deliveryRepository.getDailyCost(start, end)
                .stream()
                .map(row -> {
                    LocalDate date = (LocalDate) row[0];
                    BigDecimal cost = (BigDecimal) row[1];
                    if (cost == null) {
                        cost = BigDecimal.ZERO;
                    }
                    return new DeliveryDailyCostDto(date, cost);
                })
                .collect(Collectors.toList());
        dto.setDailyCost(dailyCost);

        // Топ препаратов по количеству поставки
        List<TopDeliveredDrugDto> topDeliveredDrugs =
                deliveryRepository.getTopDeliveredDrugs(PageRequest.of(0, topSize))
                        .stream()
                        .map(row -> {
                            String drugName = (String) row[0];
                            Long quantity = (Long) row[1];
                            if (quantity == null) {
                                quantity = 0L;
                            }
                            return new TopDeliveredDrugDto(drugName, quantity);
                        })
                        .collect(Collectors.toList());
        dto.setTopDeliveredDrugs(topDeliveredDrugs);

        return dto;
    }

    // --------- КЛИЕНТЫ ---------

    public ClientAnalyticsSummaryDto getClientAnalytics(LocalDate start, LocalDate end, int topSize) {
        ClientAnalyticsSummaryDto dto = new ClientAnalyticsSummaryDto();

        // Все продажи в период
        List<app.entities.Sale> salesInPeriod = saleRepository.findBySaleDateBetween(start, end);

        // Множество клиентов, которые покупали в период
        Set<Integer> clientsInPeriod = salesInPeriod.stream()
                .filter(s -> s.getClient() != null)
                .map(s -> s.getClient().getId())
                .collect(Collectors.toSet());

        long uniqueClientsCount = clientsInPeriod.size();
        dto.setUniqueClientsCount(uniqueClientsCount);

        // Общее количество продаж в период
        long totalOrdersInPeriod = salesInPeriod.size();

        // Среднее число покупок на клиента
        BigDecimal averagePurchasesPerClient = BigDecimal.ZERO;
        if (uniqueClientsCount > 0 && totalOrdersInPeriod > 0) {
            averagePurchasesPerClient = BigDecimal
                    .valueOf(totalOrdersInPeriod)
                    .divide(BigDecimal.valueOf(uniqueClientsCount), 2, RoundingMode.HALF_UP);
        }
        dto.setAveragePurchasesPerClient(averagePurchasesPerClient);

        // Общая выручка за период
        BigDecimal totalRevenue = saleRepository.getTotalRevenue(start, end);
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }

        BigDecimal averageCheckPerClient = BigDecimal.ZERO;
        if (uniqueClientsCount > 0 && totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            averageCheckPerClient = totalRevenue
                    .divide(BigDecimal.valueOf(uniqueClientsCount), 2, RoundingMode.HALF_UP);
        }
        dto.setAverageCheckPerClient(averageCheckPerClient);

        // Данные о первой покупке каждого клиента
        List<Object[]> firstSalesRaw = saleRepository.getClientFirstSaleDates();
        Map<Integer, LocalDate> firstSaleByClient = new HashMap<>();
        for (Object[] row : firstSalesRaw) {
            Integer clientId = (Integer) row[0];
            LocalDate firstDate = (LocalDate) row[1];
            if (clientId != null && firstDate != null) {
                firstSaleByClient.put(clientId, firstDate);
            }
        }

        long newClients = 0L;
        long returningClients = 0L;

        // Для динамики привлечения новых клиентов по дням
        Map<LocalDate, Long> newClientsByDate = new HashMap<>();

        for (Integer clientId : clientsInPeriod) {
            LocalDate firstDate = firstSaleByClient.get(clientId);
            if (firstDate == null) {
                continue;
            }

            if (!firstDate.isBefore(start) && !firstDate.isAfter(end)) {
                // Это новый клиент (первый заказ в периоде)
                newClients++;

                newClientsByDate.merge(firstDate, 1L, Long::sum);
            } else if (firstDate.isBefore(start)) {
                // Это постоянный клиент (первый заказ был до периода)
                returningClients++;
            }
        }

        dto.setNewClients(newClients);
        dto.setReturningClients(returningClients);

        // Собираем список по дням
        List<DailyNewClientsDto> dailyNewClients = newClientsByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new DailyNewClientsDto(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        dto.setDailyNewClients(dailyNewClients);

        // Топ клиентов по выручке
        List<ClientTopDto> topClients = saleRepository
                .getTopClientsForPeriod(start, end, PageRequest.of(0, topSize))
                .stream()
                .map(row -> {
                    Integer clientId = (Integer) row[0];
                    Long ordersCount = (Long) row[1];
                    BigDecimal revenue = (BigDecimal) row[2];
                    if (ordersCount == null) {
                        ordersCount = 0L;
                    }
                    if (revenue == null) {
                        revenue = BigDecimal.ZERO;
                    }
                    BigDecimal avgCheck = BigDecimal.ZERO;
                    if (ordersCount > 0 && revenue.compareTo(BigDecimal.ZERO) > 0) {
                        avgCheck = revenue
                                .divide(BigDecimal.valueOf(ordersCount), 2, RoundingMode.HALF_UP);
                    }
                    return new ClientTopDto(clientId, ordersCount, revenue, avgCheck);
                })
                .collect(Collectors.toList());
        dto.setTopClients(topClients);

        return dto;
    }
}
