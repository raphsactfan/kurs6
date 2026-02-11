package app.dto;

import java.util.List;

public class CreateDeliveryRequest {

    private Long supplierId;
    private Long warehouseId;
    private Long responsibleUserId;
    private List<DeliveryItemDto> items;

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Long getResponsibleUserId() {
        return responsibleUserId;
    }

    public void setResponsibleUserId(Long responsibleUserId) {
        this.responsibleUserId = responsibleUserId;
    }

    public List<DeliveryItemDto> getItems() {
        return items;
    }

    public void setItems(List<DeliveryItemDto> items) {
        this.items = items;
    }
}
