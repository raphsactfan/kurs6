package app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SupplierDrugId implements Serializable {

    @Column(name = "SupplierID")
    private int supplierId;

    @Column(name = "DrugID")
    private int drugId;

    public SupplierDrugId() {
    }

    public SupplierDrugId(int supplierId, int drugId) {
        this.supplierId = supplierId;
        this.drugId = drugId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public int getDrugId() {
        return drugId;
    }

    public void setDrugId(int drugId) {
        this.drugId = drugId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SupplierDrugId that)) return false;
        return supplierId == that.supplierId && drugId == that.drugId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierId, drugId);
    }
}

