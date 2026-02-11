package app;

import app.dao.AddressRepository;
import app.dao.ClientRepository;
import app.dao.DeliveryRepository;
import app.dao.DrugRepository;
import app.dao.SaleRepository;
import app.dto.DailyRevenueDto;
import app.dto.SalesSummaryDto;
import app.dto.TopProductDto;
import app.entities.Address;
import app.entities.Client;
import app.entities.Drug;
import app.services.ClientService;
import app.services.DrugService;
import app.services.StatisticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServiceTests {

    // ====== DrugService ======
    @Mock
    private DrugRepository drugRepository;

    @InjectMocks
    private DrugService drugService;

    // ====== ClientService ======
    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AddressRepository addressRepository;

    private ClientService clientService;

    // ====== StatisticsService ======
    @Mock
    private SaleRepository saleRepository;

    @Mock
    private DeliveryRepository deliveryRepository;

    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientRepository, addressRepository);
        statisticsService = new StatisticsService(saleRepository, deliveryRepository);
    }

    // ---------- 1 ----------
    @Test
    void testGetAllDrugs_returnsAllFromRepository() {
        Drug d1 = new Drug();
        Drug d2 = new Drug();

        when(drugRepository.findAll()).thenReturn(Arrays.asList(d1, d2));

        List<Drug> result = drugService.getAllDrugs();

        assertEquals(2, result.size());
        verify(drugRepository, times(1)).findAll();
    }

    // ---------- 2 ----------
    @Test
    void testGetDrugById_found() {
        Drug drug = new Drug();
        drug.setId(5);

        when(drugRepository.findById(5)).thenReturn(Optional.of(drug));

        Optional<Drug> result = drugService.getDrugById(5);

        assertTrue(result.isPresent());
        assertEquals(5, result.get().getId());
        verify(drugRepository).findById(5);
    }

    // ---------- 3 ----------
    @Test
    void testGetDrugById_notFound() {
        when(drugRepository.findById(999)).thenReturn(Optional.empty());

        Optional<Drug> result = drugService.getDrugById(999);

        assertTrue(result.isEmpty());
        verify(drugRepository).findById(999);
    }

    // ---------- 4 ----------
    @Test
    void testAddDrug_savesAndReturnsEntity() {
        Drug toSave = new Drug();
        toSave.setName("New");

        Drug saved = new Drug();
        saved.setId(1);
        saved.setName("New");

        when(drugRepository.save(toSave)).thenReturn(saved);

        Drug result = drugService.addDrug(toSave);

        assertEquals(1, result.getId());
        assertEquals("New", result.getName());
        verify(drugRepository).save(toSave);
    }

    // ---------- 5 ----------
    @Test
    void testUpdateDrug_existingUpdatesFieldsAndSaves() {
        int id = 10;

        Drug existing = new Drug();
        existing.setId(id);
        existing.setName("Old name");
        existing.setManufacturer("Old manuf");
        existing.setExpirationDate(12);

        Drug updated = new Drug();
        updated.setName("New name");
        updated.setManufacturer("New manuf");
        updated.setExpirationDate(24);

        when(drugRepository.findById(id)).thenReturn(Optional.of(existing));
        when(drugRepository.save(existing)).thenReturn(existing);

        Drug result = drugService.updateDrug(id, updated);

        assertEquals("New name", result.getName());
        assertEquals("New manuf", result.getManufacturer());
        assertEquals(24, result.getExpirationDate());
        verify(drugRepository).findById(id);
        verify(drugRepository).save(existing);
    }

    // ---------- 6 ----------
    @Test
    void testUpdateDrug_notExisting_throwsRuntimeException() {
        int id = 999;
        Drug updated = new Drug();

        when(drugRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> drugService.updateDrug(id, updated));

        verify(drugRepository).findById(id);
        verify(drugRepository, never()).save(any());
    }

    // ---------- 7 ----------
    @Test
    void testDeleteDrug_delegatesToRepository() {
        int id = 3;

        drugService.deleteDrug(id);

        verify(drugRepository).deleteById(id);
    }

    // ---------- 8 ----------
    @Test
    void testClientService_getAll_returnsFromRepository() {
        Client c1 = new Client();
        Client c2 = new Client();

        when(clientRepository.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<Client> result = clientService.getAll();

        assertEquals(2, result.size());
        verify(clientRepository).findAll();
    }

    // ---------- 9 ----------
    @Test
    void testClientService_updateNullAddress_clearsAddressAndSaves() {
        int id = 1;

        Client existing = new Client();
        existing.setId(id);
        existing.setName("Old");
        existing.setPhone("000");
        existing.setAddress(new Address()); // было что-то в адресе

        Client updated = new Client();
        updated.setName("New");
        updated.setPhone("111");
        // адрес не передаём/равен null -> должен очиститься
        updated.setAddress(null);

        when(clientRepository.findById(id)).thenReturn(Optional.of(existing));
        when(clientRepository.save(existing)).thenReturn(existing);

        Client result = clientService.update(id, updated);

        assertEquals("New", result.getName());
        assertEquals("111", result.getPhone());
        assertNull(result.getAddress(), "Адрес у клиента должен быть очищен");
        verify(clientRepository).findById(id);
        verify(clientRepository).save(existing);
        verify(addressRepository, never()).save(any());
    }

    // ---------- 10 ----------
    @Test
    void testClientService_updateWithNewAddress_savesAddressAndClient() {
        int id = 2;

        Client existing = new Client();
        existing.setId(id);
        existing.setName("Old");
        existing.setPhone("000");
        existing.setAddress(null);

        Address newAddress = new Address();
        newAddress.setCountry("Belarus");
        newAddress.setCity("Minsk");
        newAddress.setStreet("Some street, 1");

        Client updated = new Client();
        updated.setName("New");
        updated.setPhone("111");
        updated.setAddress(newAddress);

        Address savedAddress = new Address();
        savedAddress.setId(10);
        savedAddress.setCountry("Belarus");
        savedAddress.setCity("Minsk");
        savedAddress.setStreet("Some street, 1");

        when(clientRepository.findById(id)).thenReturn(Optional.of(existing));
        when(addressRepository.save(any(Address.class))).thenReturn(savedAddress);
        when(clientRepository.save(any(Client.class))).thenReturn(existing);

        Client result = clientService.update(id, updated);

        assertEquals("New", result.getName());
        assertEquals("111", result.getPhone());
        assertNotNull(result.getAddress());
        assertEquals(10, result.getAddress().getId());
        assertEquals("Belarus", result.getAddress().getCountry());
        assertEquals("Minsk", result.getAddress().getCity());
        assertEquals("Some street, 1", result.getAddress().getStreet());

        verify(clientRepository).findById(id);
        verify(addressRepository).save(any(Address.class));
        verify(clientRepository).save(existing);
    }
}
