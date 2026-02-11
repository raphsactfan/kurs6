package app.services;

import app.dao.DrugRepository;
import app.dao.SupplierDrugRepository;
import app.dao.SupplierRepository;
import app.entities.Drug;
import app.entities.Supplier;
import app.entities.SupplierDrug;
import app.entities.SupplierDrugId;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class SupplierDrugService {

    private final SupplierDrugRepository supplierDrugRepository;
    private final SupplierRepository supplierRepository;
    private final DrugRepository drugRepository;

    public SupplierDrugService(SupplierDrugRepository supplierDrugRepository,
                               SupplierRepository supplierRepository,
                               DrugRepository drugRepository) {
        this.supplierDrugRepository = supplierDrugRepository;
        this.supplierRepository = supplierRepository;
        this.drugRepository = drugRepository;
    }

    public List<SupplierDrug> getAll() {
        return supplierDrugRepository.findAll();
    }

    public List<SupplierDrug> getBySupplier(int supplierId) {
        return supplierDrugRepository.findBySupplier_Id(supplierId);
    }

    public SupplierDrug getOne(int supplierId, int drugId) {
        SupplierDrugId id = new SupplierDrugId(supplierId, drugId);
        return supplierDrugRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND,
                        "Запись (поставщик " + supplierId + ", препарат " + drugId + ") не найдена"
                ));
    }

    public SupplierDrug create(int supplierId, int drugId, BigDecimal price) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Поставщик с ID=" + supplierId + " не найден"));

        Drug drug = drugRepository.findById(drugId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Препарат с ID=" + drugId + " не найден"));

        SupplierDrug entity = new SupplierDrug();
        SupplierDrugId id = new SupplierDrugId(supplierId, drugId);
        entity.setId(id);
        entity.setSupplier(supplier);
        entity.setDrug(drug);
        entity.setPrice(price);

        return supplierDrugRepository.save(entity);
    }

    public SupplierDrug updatePrice(int supplierId, int drugId, BigDecimal price) {
        SupplierDrug entity = getOne(supplierId, drugId);
        entity.setPrice(price);
        return supplierDrugRepository.save(entity);
    }

    public void delete(int supplierId, int drugId) {
        SupplierDrugId id = new SupplierDrugId(supplierId, drugId);
        if (!supplierDrugRepository.existsById(id)) {
            throw new ResponseStatusException(
                    NOT_FOUND,
                    "Запись (поставщик " + supplierId + ", препарат " + drugId + ") не найдена"
            );
        }
        supplierDrugRepository.deleteById(id);
    }
}
