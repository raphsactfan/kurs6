package app.dao;

import app.entities.Delivery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Integer> {

    // Поставки в диапазоне дат
    List<Delivery> findByDeliveryDateBetween(LocalDate start, LocalDate end);

    // Кол-во поставок в диапазоне
    Long countByDeliveryDateBetween(LocalDate start, LocalDate end);

    // Общая стоимость поставок
    @Query("""
        SELECT SUM(dd.quantity * dd.price)
        FROM Delivery d
        JOIN d.drugDeliveries dd
        WHERE d.deliveryDate BETWEEN :start AND :end
        """)
    BigDecimal getTotalCost(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // Динамика стоимости поставок по дням
    @Query("""
        SELECT d.deliveryDate, SUM(dd.quantity * dd.price)
        FROM Delivery d
        JOIN d.drugDeliveries dd
        WHERE d.deliveryDate BETWEEN :start AND :end
        GROUP BY d.deliveryDate
        ORDER BY d.deliveryDate
        """)
    List<Object[]> getDailyCost(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // Топ препаратов по количеству поставки
    @Query("""
        SELECT dd.drug.name, SUM(dd.quantity)
        FROM Delivery d
        JOIN d.drugDeliveries dd
        GROUP BY dd.drug.name
        ORDER BY SUM(dd.quantity) DESC
        """)
    List<Object[]> getTopDeliveredDrugs(Pageable pageable);
}
