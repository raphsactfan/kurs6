package app.controllers;

import app.entities.Drug;
import app.services.DrugService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/drugs")
public class DrugController {

    @Autowired
    private DrugService drugService;

    // Получение всех препаратов
    @GetMapping
    public List<Drug> getAll() {
        return drugService.getAllDrugs();
    }

    // Получение препарата по ID
    @GetMapping("/{id}")
    public ResponseEntity<Drug> getById(@PathVariable int id) {
        Optional<Drug> drug = drugService.getDrugById(id);
        if (drug.isPresent()) {
            return ResponseEntity.ok(drug.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Добавление нового препарата
    @PostMapping
    public Drug add(@RequestBody Drug drug) {
        return drugService.addDrug(drug);
    }

    // Обновление существующего препарата
    @PutMapping("/{id}")
    public ResponseEntity<Drug> update(@PathVariable int id, @RequestBody Drug updatedDrug) {
        try {
            Drug drug = drugService.updateDrug(id, updatedDrug);
            return ResponseEntity.ok(drug);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // Удаление препарата
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        drugService.deleteDrug(id);
        return ResponseEntity.noContent().build();
    }
}
