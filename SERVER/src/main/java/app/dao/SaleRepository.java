package app.dao;

import app.entities.Sale;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

    default List<Sale> findAllOrdered() {
        return findAll(Sort.by(Sort.Direction.DESC, "saleDate", "id"));
    }

    // Продажи в диапазоне дат
    List<Sale> findBySaleDateBetween(LocalDate start, LocalDate end);

    // Количество продаж в диапазоне
    Long countBySaleDateBetween(LocalDate start, LocalDate end);

    // Общая выручка
    @Query("""
        SELECT SUM(ds.quantity * ds.price)
        FROM Sale s
        JOIN s.drugSales ds
        WHERE s.saleDate BETWEEN :start AND :end
        """)
    BigDecimal getTotalRevenue(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // Динамика выручки по дням
    @Query("""
        SELECT s.saleDate, SUM(ds.quantity * ds.price)
        FROM Sale s
        JOIN s.drugSales ds
        WHERE s.saleDate BETWEEN :start AND :end
        GROUP BY s.saleDate
        ORDER BY s.saleDate
        """)
    List<Object[]> getDailyRevenue(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // Топ продаваемых препаратов
    @Query("""
        SELECT ds.drug.name, SUM(ds.quantity)
        FROM Sale s
        JOIN s.drugSales ds
        GROUP BY ds.drug.name
        ORDER BY SUM(ds.quantity) DESC
        """)
    List<Object[]> getTopProducts(Pageable pageable);

    // ---- АНАЛИТИКА КЛИЕНТОВ ----

    // Для каждого клиента - дата его первого заказа
    @Query("""
        SELECT s.client.id, MIN(s.saleDate)
        FROM Sale s
        WHERE s.client IS NOT NULL
        GROUP BY s.client.id
        """)
    List<Object[]> getClientFirstSaleDates();

    // Топ клиентов по выручке за период
    @Query("""
        SELECT s.client.id,
               COUNT(DISTINCT s.id),
               SUM(ds.quantity * ds.price)
        FROM Sale s
        JOIN s.drugSales ds
        WHERE s.client IS NOT NULL
          AND s.saleDate BETWEEN :start AND :end
        GROUP BY s.client.id
        ORDER BY SUM(ds.quantity * ds.price) DESC
        """)
    List<Object[]> getTopClientsForPeriod(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            Pageable pageable
    );
}
