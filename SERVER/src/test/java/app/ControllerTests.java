package app;

import app.controllers.ClientController;
import app.controllers.DeliveryController;
import app.controllers.DrugController;
import app.controllers.SaleController;
import app.dto.CreateDeliveryRequest;
import app.dto.DeliveryHistoryItemDto;
import app.dto.CreateSaleRequest;
import app.dto.SaleHistoryItemDto;
import app.entities.Client;
import app.entities.Delivery;
import app.entities.Drug;
import app.services.ClientService;
import app.services.DeliveryService;
import app.services.DrugService;
import app.services.SaleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ControllerTests {

    // ====== Моки сервисов ======
    @Mock
    private DrugService drugService;

    @Mock
    private ClientService clientService;

    @Mock
    private DeliveryService deliveryService;

    @Mock
    private SaleService saleService;

    // ====== Контроллеры с инжектнутыми моками ======
    @InjectMocks
    private DrugController drugController;

    @InjectMocks
    private ClientController clientController;

    @InjectMocks
    private DeliveryController deliveryController;

    @InjectMocks
    private SaleController saleController;

    // ---------- 1 ----------
    @Test
    void testGetAllDrugs_returnsDrugsFromService() {
        Drug d1 = new Drug();
        d1.setId(1);
        Drug d2 = new Drug();
        d2.setId(2);

        List<Drug> drugs = Arrays.asList(d1, d2);

        when(drugService.getAllDrugs()).thenReturn(drugs);

        List<Drug> result = drugController.getAll();

        assertEquals(2, result.size());
        assertEquals(drugs, result);
        verify(drugService, times(1)).getAllDrugs();
    }

    // ---------- 2 ----------
    @Test
    void testGetDrugById_found() {
        Drug drug = new Drug();
        drug.setId(10);
        drug.setName("TestDrug");

        when(drugService.getDrugById(10)).thenReturn(Optional.of(drug));

        ResponseEntity<Drug> response = drugController.getById(10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().getId());
        assertEquals("TestDrug", response.getBody().getName());
        verify(drugService).getDrugById(10);
    }

    // ---------- 3 ----------
    @Test
    void testGetDrugById_notFound() {
        when(drugService.getDrugById(999)).thenReturn(Optional.empty());

        ResponseEntity<Drug> response = drugController.getById(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(drugService).getDrugById(999);
    }

    // ---------- 4 ----------
    @Test
    void testUpdateDrug_success() {
        int id = 5;
        Drug updated = new Drug();
        updated.setName("New name");
        updated.setManufacturer("New manuf");
        updated.setExpirationDate(24);

        Drug saved = new Drug();
        saved.setId(id);
        saved.setName("New name");
        saved.setManufacturer("New manuf");
        saved.setExpirationDate(24);

        when(drugService.updateDrug(id, updated)).thenReturn(saved);

        ResponseEntity<Drug> response = drugController.update(id, updated);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().getId());
        verify(drugService).updateDrug(id, updated);
    }

    // ---------- 5 ----------
    @Test
    void testUpdateDrug_notFound_returnsBadRequest() {
        int id = 123;
        Drug updated = new Drug();

        when(drugService.updateDrug(id, updated))
                .thenThrow(new RuntimeException("Препарат не найден"));

        ResponseEntity<Drug> response = drugController.update(id, updated);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(drugService).updateDrug(id, updated);
    }

    // ---------- 6 ----------
    @Test
    void testDeleteDrug_returnsNoContent() {
        int id = 7;

        ResponseEntity<Void> response = drugController.delete(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(drugService, times(1)).deleteDrug(id);
    }

    // ---------- 7 ----------
    @Test
    void testUpdateClient_returnsUpdatedClient() {
        int id = 1;
        Client incoming = new Client();
        incoming.setName("New Name");
        incoming.setPhone("123456");

        Client updated = new Client();
        updated.setId(id);
        updated.setName("New Name");
        updated.setPhone("123456");

        when(clientService.update(id, incoming)).thenReturn(updated);

        Client result = clientController.update(id, incoming);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("New Name", result.getName());
        verify(clientService).update(id, incoming);
    }

    // ---------- 8 ----------
    @Test
    void testDeleteClient_returnsNoContent() {
        int id = 2;

        ResponseEntity<Void> response = clientController.delete(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clientService).delete(id);
    }

    // ---------- 9 ----------
    @Test
    void testCreateDelivery_returnsCreatedWithBody() {
        CreateDeliveryRequest request = new CreateDeliveryRequest();
        Delivery delivery = new Delivery();
        delivery.setId(100);

        when(deliveryService.createDelivery(request)).thenReturn(delivery);

        ResponseEntity<Delivery> response = deliveryController.createDelivery(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(100, response.getBody().getId());
        verify(deliveryService).createDelivery(request);
    }

    // ---------- 10 ----------
    @Test
    void testGetDeliveryHistory_returnsListFromService() {
        DeliveryHistoryItemDto item = new DeliveryHistoryItemDto();
        item.setId(1);

        when(deliveryService.getDeliveryHistory())
                .thenReturn(Collections.singletonList(item));

        List<DeliveryHistoryItemDto> result = deliveryController.getDeliveryHistory();

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        verify(deliveryService).getDeliveryHistory();
    }
}
