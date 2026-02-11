package app.controllers;

import app.dto.CreateSaleRequest;
import app.dto.SaleHistoryItemDto;
import app.services.SaleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "*")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    // Создание продажи
    @PostMapping
    public ResponseEntity<Void> createSale(@RequestBody CreateSaleRequest request) {
        saleService.createSale(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // История продаж
    @GetMapping
    public List<SaleHistoryItemDto> getSaleHistory() {
        return saleService.getSaleHistory();
    }
}
