package app.controllers;

import app.dto.CreateDeliveryRequest;
import app.dto.DeliveryHistoryItemDto;
import app.entities.Delivery;
import app.services.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // Создание поставки
    @PostMapping
    public ResponseEntity<Delivery> createDelivery(@RequestBody CreateDeliveryRequest request) {
        Delivery delivery = deliveryService.createDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(delivery);
    }

    // История поставок
    @GetMapping
    public List<DeliveryHistoryItemDto> getDeliveryHistory() {
        return deliveryService.getDeliveryHistory();
    }
}
