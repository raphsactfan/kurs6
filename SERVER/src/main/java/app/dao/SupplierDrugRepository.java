package app.dao;

import app.entities.SupplierDrug;
import app.entities.SupplierDrugId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierDrugRepository extends JpaRepository<SupplierDrug, SupplierDrugId> {

    List<SupplierDrug> findBySupplier_Id(int supplierId);

    Optional<SupplierDrug> findBySupplier_IdAndDrug_Id(int supplierId, int drugId);
}
