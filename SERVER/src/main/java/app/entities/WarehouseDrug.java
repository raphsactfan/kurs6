package app.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Warehouse_Drug")
public class WarehouseDrug {

    @EmbeddedId
    private WarehouseDrugId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("warehouseId")
    @JoinColumn(name = "WarehouseID")
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("drugId")
    @JoinColumn(name = "DrugID")
    private Drug drug;

    @Column(name = "Quantity", nullable = false)
    private Integer quantity;

    public WarehouseDrug() {
    }

    public WarehouseDrug(Warehouse warehouse, Drug drug, Integer quantity) {
        this.warehouse = warehouse;
        this.drug = drug;
        this.quantity = quantity;
        this.id = new WarehouseDrugId(warehouse.getId(), drug.getId());
    }

    public WarehouseDrugId getId() {
        return id;
    }

    public void setId(WarehouseDrugId id) {
        this.id = id;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
        if (id == null) {
            id = new WarehouseDrugId();
        }
        this.id.setWarehouseId(warehouse.getId());
    }

    public Drug getDrug() {
        return drug;
    }

    public void setDrug(Drug drug) {
        this.drug = drug;
        if (id == null) {
            id = new WarehouseDrugId();
        }
        this.id.setDrugId(drug.getId());
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
