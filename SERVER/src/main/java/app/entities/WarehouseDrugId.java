package app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WarehouseDrugId implements Serializable {

    @Column(name = "WarehouseID")
    private Integer warehouseId;

    @Column(name = "DrugID")
    private Integer drugId;

    public WarehouseDrugId() {
    }

    public WarehouseDrugId(Integer warehouseId, Integer drugId) {
        this.warehouseId = warehouseId;
        this.drugId = drugId;
    }

    public Integer getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Integer warehouseId) {
        this.warehouseId = warehouseId;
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
        if (!(o instanceof WarehouseDrugId)) return false;
        WarehouseDrugId that = (WarehouseDrugId) o;
        return Objects.equals(warehouseId, that.warehouseId) &&
                Objects.equals(drugId, that.drugId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(warehouseId, drugId);
    }
}
