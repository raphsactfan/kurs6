package app.dao;

import app.entities.DrugSale;
import app.entities.DrugSaleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DrugSaleRepository extends JpaRepository<DrugSale, DrugSaleId> {
}

