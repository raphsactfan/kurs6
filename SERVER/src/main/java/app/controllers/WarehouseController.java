package app.controllers;

import app.dto.WarehouseDrugDTO;
import app.entities.Warehouse;
import app.services.WarehouseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    // Получить все склады
    @GetMapping
    public List<Warehouse> getAll() {
        return warehouseService.getAll();
    }

    // Получить один склад
    @GetMapping("/{id}")
    public Warehouse getById(@PathVariable int id) {
        return warehouseService.getById(id);
    }

    // Получить все препараты на складе
    @GetMapping("/{id}/drugs")
    public List<WarehouseDrugDTO> getWarehouseDrugs(@PathVariable int id) {
        return warehouseService.getWarehouseDrugs(id);
    }

    // Создать склад
    @PostMapping
    public Warehouse create(@RequestBody Warehouse warehouse) {
        return warehouseService.create(warehouse);
    }

    // Обновить склад
    @PutMapping("/{id}")
    public Warehouse update(@PathVariable int id,
                            @RequestBody Warehouse warehouse) {
        return warehouseService.update(id, warehouse);
    }

    // Удалить склад
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        warehouseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
