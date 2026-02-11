package app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DrugDeliveryId implements Serializable {

    @Column(name = "DrugID")
    private Integer drugId;

    @Column(name = "DeliveryID")
    private Integer deliveryId;

    public DrugDeliveryId() {
    }

    public DrugDeliveryId(Integer drugId, Integer deliveryId) {
        this.drugId = drugId;
        this.deliveryId = deliveryId;
    }

    public Integer getDrugId() {
        return drugId;
    }

    public void setDrugId(Integer drugId) {
        this.drugId = drugId;
    }

    public Integer getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Integer deliveryId) {
        this.deliveryId = deliveryId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DrugDeliveryId that = (DrugDeliveryId) o;
        return Objects.equals(drugId, that.drugId) &&
                Objects.equals(deliveryId, that.deliveryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(drugId, deliveryId);
    }
}
