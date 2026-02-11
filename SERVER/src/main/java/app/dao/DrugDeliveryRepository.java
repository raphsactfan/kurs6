package app.dao;

import app.entities.DrugDelivery;
import app.entities.DrugDeliveryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DrugDeliveryRepository extends JpaRepository<DrugDelivery, DrugDeliveryId> {
}
