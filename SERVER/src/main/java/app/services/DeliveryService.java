package app.services;

import app.dao.*;
import app.dto.CreateDeliveryRequest;
import app.dto.DeliveryItemDto;
import app.dto.DeliveryHistoryDrugDto;
import app.dto.DeliveryHistoryItemDto;
import app.entities.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final DrugRepository drugRepository;
    private final SupplierDrugRepository supplierDrugRepository;
    private final DrugDeliveryRepository drugDeliveryRepository;
    private final WarehouseDrugRepository warehouseDrugRepository;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           SupplierRepository supplierRepository,
                           WarehouseRepository warehouseRepository,
                           UserRepository userRepository,
                           DrugRepository drugRepository,
                           SupplierDrugRepository supplierDrugRepository,
                           DrugDeliveryRepository drugDeliveryRepository,
                           WarehouseDrugRepository warehouseDrugRepository) {
        this.deliveryRepository = deliveryRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.userRepository = userRepository;
        this.drugRepository = drugRepository;
        this.supplierDrugRepository = supplierDrugRepository;
        this.drugDeliveryRepository = drugDeliveryRepository;
        this.warehouseDrugRepository = warehouseDrugRepository;
    }

    @Transactional
    public Delivery createDelivery(CreateDeliveryRequest request) {

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Список позиций поставки пуст");
        }

        Supplier supplier = supplierRepository
                .findById(request.getSupplierId().intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Поставщик не найден"));

        Warehouse warehouse = warehouseRepository
                .findById(request.getWarehouseId().intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Склад не найден"));

        User user = userRepository
                .findById(request.getResponsibleUserId().intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Delivery delivery = new Delivery();
        delivery.setSupplier(supplier);
        delivery.setWarehouse(warehouse);
        delivery.setResponsibleUser(user);
        delivery.setDeliveryDate(LocalDate.now());

        delivery = deliveryRepository.save(delivery);

        for (DeliveryItemDto item : request.getItems()) {

            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                continue;
            }

            Drug drug = drugRepository.findById(item.getDrugId().intValue())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Препарат не найден"));

            SupplierDrug supplierDrug = supplierDrugRepository
                    .findBySupplier_IdAndDrug_Id(
                            request.getSupplierId().intValue(),
                            item.getDrugId().intValue()
                    )
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "У поставщика нет препарата с ID = " + item.getDrugId()
                    ));

            DrugDelivery drugDelivery = new DrugDelivery();
            drugDelivery.setDelivery(delivery);
            drugDelivery.setDrug(drug);
            drugDelivery.setPrice(supplierDrug.getPrice());
            drugDelivery.setQuantity(item.getQuantity());

            drugDeliveryRepository.save(drugDelivery);

            WarehouseDrugId wdId = new WarehouseDrugId(warehouse.getId(), drug.getId());
            WarehouseDrug warehouseDrug = warehouseDrugRepository.findById(wdId).orElse(null);

            if (warehouseDrug == null) {
                warehouseDrug = new WarehouseDrug();
                warehouseDrug.setId(wdId);
                warehouseDrug.setWarehouse(warehouse);
                warehouseDrug.setDrug(drug);
                warehouseDrug.setQuantity(item.getQuantity());
            } else {
                warehouseDrug.setQuantity(
                        warehouseDrug.getQuantity() + item.getQuantity()
                );
            }

            warehouseDrugRepository.save(warehouseDrug);
        }

        return deliveryRepository.findById(delivery.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка сохранения поставки"
                ));
    }

    @Transactional(readOnly = true)
    public List<DeliveryHistoryItemDto> getDeliveryHistory() {
        // сортировка по дате (сначала свежие), затем по id
        List<Delivery> deliveries = deliveryRepository.findAll(
                Sort.by(Sort.Direction.DESC, "deliveryDate")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        return deliveries.stream()
                .map(this::mapToHistoryDto)
                .collect(Collectors.toList());
    }

    private DeliveryHistoryItemDto mapToHistoryDto(Delivery delivery) {
        DeliveryHistoryItemDto dto = new DeliveryHistoryItemDto();
        dto.setId(delivery.getId());
        dto.setDeliveryDate(delivery.getDeliveryDate());

        dto.setSupplierName(
                delivery.getSupplier() != null ? delivery.getSupplier().getName() : null
        );
        dto.setWarehouseName(
                delivery.getWarehouse() != null ? delivery.getWarehouse().getName() : null
        );
        dto.setResponsibleUserLogin(
                delivery.getResponsibleUser() != null ? delivery.getResponsibleUser().getLogin() : null
        );

        List<DeliveryHistoryDrugDto> items = delivery.getDrugDeliveries().stream()
                .map(dd -> {
                    DeliveryHistoryDrugDto i = new DeliveryHistoryDrugDto();
                    if (dd.getDrug() != null) {
                        i.setDrugName(dd.getDrug().getName());
                        i.setManufacturer(dd.getDrug().getManufacturer());
                    }
                    i.setPrice(dd.getPrice());
                    i.setQuantity(dd.getQuantity());

                    BigDecimal price = dd.getPrice() != null ? dd.getPrice() : BigDecimal.ZERO;
                    Integer qty = dd.getQuantity() != null ? dd.getQuantity() : 0;
                    i.setLineTotal(price.multiply(BigDecimal.valueOf(qty)));

                    return i;
                })
                .collect(Collectors.toList());

        dto.setItems(items);

        BigDecimal total = items.stream()
                .map(DeliveryHistoryDrugDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalCost(total);

        return dto;
    }
}
