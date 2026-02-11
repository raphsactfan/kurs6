package app.dao;

import app.entities.WarehouseDrug;
import app.entities.WarehouseDrugId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseDrugRepository extends JpaRepository<WarehouseDrug, WarehouseDrugId> {

    // Найти все препараты для конкретного склада
    List<WarehouseDrug> findByWarehouseId(int warehouseId);

    // Найти конкретный препарат на конкретном складе
    Optional<WarehouseDrug> findByWarehouse_IdAndDrug_Id(Integer warehouseId, Integer drugId);
}
