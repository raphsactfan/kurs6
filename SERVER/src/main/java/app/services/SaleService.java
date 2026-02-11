package app.services;

import app.dao.*;
import app.dto.*;
import app.entities.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final DrugSaleRepository drugSaleRepository;
    private final WarehouseDrugRepository warehouseDrugRepository;
    private final ClientRepository clientRepository;
    private final AddressRepository addressRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final DrugRepository drugRepository;

    public SaleService(
            SaleRepository saleRepository,
            DrugSaleRepository drugSaleRepository,
            WarehouseDrugRepository warehouseDrugRepository,
            ClientRepository clientRepository,
            AddressRepository addressRepository,
            WarehouseRepository warehouseRepository,
            UserRepository userRepository,
            DrugRepository drugRepository
    ) {
        this.saleRepository = saleRepository;
        this.drugSaleRepository = drugSaleRepository;
        this.warehouseDrugRepository = warehouseDrugRepository;
        this.clientRepository = clientRepository;
        this.addressRepository = addressRepository;
        this.warehouseRepository = warehouseRepository;
        this.userRepository = userRepository;
        this.drugRepository = drugRepository;
    }

    @Transactional
    public Sale createSale(CreateSaleRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Список позиций продажи не может быть пустым");
        }

        Set<Integer> usedDrugIds = new HashSet<>();
        for (SaleItemDto item : request.getItems()) {
            if (item.getDrugId() == null) {
                throw new IllegalArgumentException("Не указан ID препарата в одной из позиций");
            }
            if (!usedDrugIds.add(item.getDrugId())) {
                throw new IllegalArgumentException(
                        "Препарат с ID = " + item.getDrugId() +
                                " дважды указан в списке позиций продажи. Объедините их в одну строку."
                );
            }
        }

        // Клиент (существующий или новый)
        Client client = resolveClient(request);

        // Склад
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Склад с ID = " + request.getWarehouseId() + " не найден"));

        // Ответственный пользователь
        User user = userRepository.findById(request.getResponsibleUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь с ID = " + request.getResponsibleUserId() + " не найден"));

        // Проверка позиций и остатков
        for (SaleItemDto item : request.getItems()) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Количество для препарата ID = " + item.getDrugId() + " должно быть > 0");
            }
            if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Цена продажи для препарата ID = " + item.getDrugId() + " должна быть > 0");
            }

            WarehouseDrug stock = warehouseDrugRepository
                    .findByWarehouse_IdAndDrug_Id(warehouse.getId(), item.getDrugId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "На складе нет препарата с ID = " + item.getDrugId()
                    ));

            if (stock.getQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException(
                        "Недостаточно препарата с ID = " + item.getDrugId() +
                                " на складе. Есть: " + stock.getQuantity() +
                                ", запрошено: " + item.getQuantity()
                );
            }
        }

        // Создание продажи
        Sale sale = new Sale();
        sale.setClient(client);
        sale.setWarehouse(warehouse);
        sale.setResponsibleUser(user);
        sale.setSaleDate(LocalDate.now());

        sale = saleRepository.save(sale);

        List<DrugSale> drugSales = new ArrayList<>();

        // Создание строк продажи и уменьшение остатков на складе
        for (SaleItemDto item : request.getItems()) {
            Drug drug = drugRepository.findById(item.getDrugId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Препарат с ID = " + item.getDrugId() + " не найден"));

            WarehouseDrug stock = warehouseDrugRepository
                    .findByWarehouse_IdAndDrug_Id(warehouse.getId(), drug.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "На складе нет препарата с ID = " + drug.getId()
                    ));

            int newQuantity = stock.getQuantity() - item.getQuantity();
            stock.setQuantity(newQuantity);
            warehouseDrugRepository.save(stock);

            DrugSale drugSale = new DrugSale();
            DrugSaleId id = new DrugSaleId(sale.getId(), drug.getId());
            drugSale.setId(id);
            drugSale.setSale(sale);
            drugSale.setDrug(drug);
            drugSale.setPrice(item.getPrice());
            drugSale.setQuantity(item.getQuantity());

            drugSales.add(drugSale);
        }

        sale.setDrugSales(drugSales);

        return sale;
    }

    private Client resolveClient(CreateSaleRequest request) {
        if (request.getClientId() != null) {
            return clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Клиент с ID = " + request.getClientId() + " не найден"));
        }

        NewClientDto newClientDto = request.getNewClient();
        if (newClientDto == null) {
            throw new IllegalArgumentException(
                    "Не указан ни существующий клиент, ни данные нового клиента");
        }

        if (newClientDto.getName() == null || newClientDto.getName().isBlank()) {
            throw new IllegalArgumentException("Имя клиента не может быть пустым");
        }

        Client client = new Client();
        client.setName(newClientDto.getName());
        client.setPhone(newClientDto.getPhone());

        if (newClientDto.getAddress() != null) {
            AddressDto addressDto = newClientDto.getAddress();
            Address address = new Address();
            address.setCountry(addressDto.getCountry());
            address.setCity(addressDto.getCity());
            address.setStreet(addressDto.getStreet());
            address = addressRepository.save(address);
            client.setAddress(address);
        }

        return clientRepository.save(client);
    }

    public List<SaleHistoryItemDto> getSaleHistory() {
        List<Sale> sales = saleRepository.findAllOrdered();
        List<SaleHistoryItemDto> result = new ArrayList<>();
        for (Sale sale : sales) {
            result.add(mapToHistoryDto(sale));
        }
        return result;
    }

    private SaleHistoryItemDto mapToHistoryDto(Sale sale) {
        SaleHistoryItemDto dto = new SaleHistoryItemDto();
        dto.setId(sale.getId());
        dto.setSaleDate(sale.getSaleDate());
        dto.setClientName(sale.getClient() != null ? sale.getClient().getName() : "—");
        dto.setWarehouseName(sale.getWarehouse() != null ? sale.getWarehouse().getName() : "—");
        dto.setResponsibleUserLogin(
                sale.getResponsibleUser() != null ? sale.getResponsibleUser().getLogin() : "—"
        );

        List<SaleHistoryDrugDto> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        if (sale.getDrugSales() != null) {
            for (DrugSale ds : sale.getDrugSales()) {
                SaleHistoryDrugDto itemDto = new SaleHistoryDrugDto();
                itemDto.setDrugName(ds.getDrug().getName());
                itemDto.setManufacturer(ds.getDrug().getManufacturer());
                itemDto.setPrice(ds.getPrice());
                itemDto.setQuantity(ds.getQuantity());

                BigDecimal lineTotal = ds.getPrice()
                        .multiply(BigDecimal.valueOf(ds.getQuantity()));
                itemDto.setLineTotal(lineTotal);

                items.add(itemDto);
                total = total.add(lineTotal);
            }
        }

        dto.setItems(items);
        dto.setTotalCost(total);

        return dto;
    }
}
