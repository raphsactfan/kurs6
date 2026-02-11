package app.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Drug_Sale")
public class DrugSale {

    @EmbeddedId
    private DrugSaleId id;

    @ManyToOne
    @MapsId("saleId")
    @JoinColumn(name = "SaleID")
    private Sale sale;

    @ManyToOne
    @MapsId("drugId")
    @JoinColumn(name = "DrugID")
    private Drug drug;

    @Column(name = "Price", nullable = false)
    private BigDecimal price;

    @Column(name = "Quantity", nullable = false)
    private Integer quantity;

    public DrugSaleId getId() {
        return id;
    }

    public void setId(DrugSaleId id) {
        this.id = id;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    public Drug getDrug() {
        return drug;
    }

    public void setDrug(Drug drug) {
        this.drug = drug;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
