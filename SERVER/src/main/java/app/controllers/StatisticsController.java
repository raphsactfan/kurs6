package app.controllers;

import app.dto.ClientAnalyticsSummaryDto;
import app.dto.DeliverySummaryDto;
import app.dto.SalesSummaryDto;
import app.services.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "http://localhost:4200")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    // ---------- ПРОДАЖИ ----------

    @GetMapping("/sales/summary")
    public SalesSummaryDto getSalesSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end,

            @RequestParam(name = "topSize", defaultValue = "10")
            int topSize
    ) {
        LocalDate today = LocalDate.now();
        if (end == null) {
            end = today;
        }
        if (start == null) {
            start = end.minusDays(29);
        }
        return statisticsService.getSalesSummary(start, end, topSize);
    }

    // ---------- ПОСТАВКИ ----------

    @GetMapping("/deliveries/summary")
    public DeliverySummaryDto getDeliverySummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end,

            @RequestParam(name = "topSize", defaultValue = "10")
            int topSize
    ) {
        LocalDate today = LocalDate.now();
        if (end == null) {
            end = today;
        }
        if (start == null) {
            start = end.minusDays(29);
        }
        return statisticsService.getDeliverySummary(start, end, topSize);
    }

    // --- КЛИЕНТЫ ---

    @GetMapping("/clients/summary")
    public ClientAnalyticsSummaryDto getClientAnalytics(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end,
            @RequestParam(name = "topSize", defaultValue = "10") int topSize
    ) {
        LocalDate today = LocalDate.now();
        if (end == null) {
            end = today;
        }
        if (start == null) {
            start = end.minusDays(29);
        }
        return statisticsService.getClientAnalytics(start, end, topSize);
    }
}
