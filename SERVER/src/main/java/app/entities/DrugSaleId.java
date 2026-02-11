package app.entities;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DrugSaleId implements Serializable {

    private Integer saleId;
    private Integer drugId;

    public DrugSaleId() {
    }

    public DrugSaleId(Integer saleId, Integer drugId) {
        this.saleId = saleId;
        this.drugId = drugId;
    }

    public Integer getSaleId() {
        return saleId;
    }

    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
    }

    public Integer getDrugId() {
        return drugId;
    }

    public void setDrugId(Integer drugId) {
        this.drugId = drugId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DrugSaleId)) return false;
        DrugSaleId that = (DrugSaleId) o;
        return Objects.equals(saleId, that.saleId) &&
                Objects.equals(drugId, that.drugId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(saleId, drugId);
    }
}
