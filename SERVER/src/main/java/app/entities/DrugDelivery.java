package app.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Drug_Delivery")
public class DrugDelivery {

    @EmbeddedId
    private DrugDeliveryId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("drugId")
    @JoinColumn(name = "DrugID")
    private Drug drug;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("deliveryId")
    @JoinColumn(name = "DeliveryID")
    private Delivery delivery;

    @Column(name = "Price", nullable = false)
    private BigDecimal price;

    @Column(name = "Quantity", nullable = false)
    private Integer quantity;

    public DrugDelivery() {
    }

    public DrugDelivery(Drug drug, Delivery delivery, BigDecimal price, Integer quantity) {
        this.drug = drug;
        this.delivery = delivery;
        this.price = price;
        this.quantity = quantity;
        this.id = new DrugDeliveryId(
                drug.getId(),
                delivery.getId().intValue()
        );
    }

    public DrugDeliveryId getId() {
        return id;
    }

    public void setId(DrugDeliveryId id) {
        this.id = id;
    }

    public Drug getDrug() {
        return drug;
    }

    public void setDrug(Drug drug) {
        this.drug = drug;
        if (id == null) {
            id = new DrugDeliveryId();
        }
        this.id.setDrugId(drug.getId());
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
        if (id == null) {
            id = new DrugDeliveryId();
        }
        this.id.setDeliveryId(delivery.getId().intValue());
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
