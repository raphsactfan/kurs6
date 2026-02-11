package app.entities;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "supplier_drug")
public class SupplierDrug implements Serializable {

    @EmbeddedId
    private SupplierDrugId id;

    @ManyToOne
    @MapsId("supplierId")
    @JoinColumn(name = "SupplierID", nullable = false)
    private Supplier supplier;

    @ManyToOne
    @MapsId("drugId")
    @JoinColumn(name = "DrugID", nullable = false)
    private Drug drug;

    @Column(name = "Price", nullable = false)
    private BigDecimal price;

    public SupplierDrug() {
    }

    public SupplierDrug(Supplier supplier, Drug drug, BigDecimal price) {
        this.id = new SupplierDrugId(supplier.getId(), drug.getId());
        this.supplier = supplier;
        this.drug = drug;
        this.price = price;
    }

    public SupplierDrugId getId() {
        return id;
    }

    public void setId(SupplierDrugId id) {
        this.id = id;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
        if (supplier != null) {
            if (this.id == null) {
                this.id = new SupplierDrugId();
            }
            this.id.setSupplierId(supplier.getId());
        }
    }

    public Drug getDrug() {
        return drug;
    }

    public void setDrug(Drug drug) {
        this.drug = drug;
        if (drug != null) {
            if (this.id == null) {
                this.id = new SupplierDrugId();
            }
            this.id.setDrugId(drug.getId());
        }
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
