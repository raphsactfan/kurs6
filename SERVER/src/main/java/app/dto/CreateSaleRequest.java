package app.dto;

import java.util.List;

public class CreateSaleRequest {

    private Integer clientId;
    private NewClientDto newClient;

    private Integer warehouseId;
    private Integer responsibleUserId;

    private List<SaleItemDto> items;

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public NewClientDto getNewClient() {
        return newClient;
    }

    public void setNewClient(NewClientDto newClient) {
        this.newClient = newClient;
    }

    public Integer getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Integer warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Integer getResponsibleUserId() {
        return responsibleUserId;
    }

    public void setResponsibleUserId(Integer responsibleUserId) {
        this.responsibleUserId = responsibleUserId;
    }

    public List<SaleItemDto> getItems() {
        return items;
    }

    public void setItems(List<SaleItemDto> items) {
        this.items = items;
    }
}
