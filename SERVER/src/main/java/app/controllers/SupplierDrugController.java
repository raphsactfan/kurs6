package app.controllers;

import app.dto.SupplierDrugRequest;
import app.entities.SupplierDrug;
import app.services.SupplierDrugService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier-drugs")
public class SupplierDrugController {

    private final SupplierDrugService supplierDrugService;

    public SupplierDrugController(SupplierDrugService supplierDrugService) {
        this.supplierDrugService = supplierDrugService;
    }

    @GetMapping
    public List<SupplierDrug> getAll() {
        return supplierDrugService.getAll();
    }

    // Все препараты с ценами для конкретного поставщика
    @GetMapping("/supplier/{supplierId}")
    public List<SupplierDrug> getBySupplier(@PathVariable int supplierId) {
        return supplierDrugService.getBySupplier(supplierId);
    }

    // Одна запись
    @GetMapping("/{supplierId}/{drugId}")
    public SupplierDrug getOne(@PathVariable int supplierId,
                               @PathVariable int drugId) {
        return supplierDrugService.getOne(supplierId, drugId);
    }

    // Создание
    @PostMapping
    public SupplierDrug create(@RequestBody SupplierDrugRequest request) {
        return supplierDrugService.create(
                request.getSupplierId(),
                request.getDrugId(),
                request.getPrice()
        );
    }

    // Обновление цены
    @PutMapping("/{supplierId}/{drugId}")
    public SupplierDrug updatePrice(@PathVariable int supplierId,
                                    @PathVariable int drugId,
                                    @RequestBody SupplierDrugRequest request) {
        return supplierDrugService.updatePrice(
                supplierId,
                drugId,
                request.getPrice()
        );
    }

    // Удаление связи
    @DeleteMapping("/{supplierId}/{drugId}")
    public ResponseEntity<Void> delete(@PathVariable int supplierId,
                                       @PathVariable int drugId) {
        supplierDrugService.delete(supplierId, drugId);
        return ResponseEntity.noContent().build();
    }
}

