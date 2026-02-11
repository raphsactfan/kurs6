package app.services;

import app.dao.AddressRepository;
import app.dao.WarehouseRepository;
import app.dao.WarehouseDrugRepository;
import app.dto.WarehouseDrugDTO;
import app.entities.Address;
import app.entities.Warehouse;
import app.entities.WarehouseDrug;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final AddressRepository addressRepository;
    private final WarehouseDrugRepository warehouseDrugRepository;

    public WarehouseService(WarehouseRepository warehouseRepository,
                            AddressRepository addressRepository,
                            WarehouseDrugRepository warehouseDrugRepository) {
        this.warehouseRepository = warehouseRepository;
        this.addressRepository = addressRepository;
        this.warehouseDrugRepository = warehouseDrugRepository;
    }

    public List<Warehouse> getAll() {
        return warehouseRepository.findAll();
    }

    public Warehouse getById(int id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Склад с ID=" + id + " не найден"));
    }

    public Warehouse create(Warehouse warehouse) {
        handleAddressOnCreate(warehouse);
        return warehouseRepository.save(warehouse);
    }

    public Warehouse update(int id, Warehouse updated) {
        Warehouse existing = getById(id);

        existing.setName(updated.getName());

        Address updatedAddr = updated.getAddress();

        if (updatedAddr == null) {
            existing.setAddress(null);
        } else {
            if (updatedAddr.getId() != 0) {
                Address addrEntity = addressRepository.findById(updatedAddr.getId())
                        .orElseThrow(() -> new ResponseStatusException(
                                NOT_FOUND, "Адрес с ID=" + updatedAddr.getId() + " не найден"));

                addrEntity.setCountry(updatedAddr.getCountry());
                addrEntity.setCity(updatedAddr.getCity());
                addrEntity.setStreet(updatedAddr.getStreet());

                addressRepository.save(addrEntity);
                existing.setAddress(addrEntity);
            } else {
                Address newAddr = new Address();
                newAddr.setCountry(updatedAddr.getCountry());
                newAddr.setCity(updatedAddr.getCity());
                newAddr.setStreet(updatedAddr.getStreet());

                newAddr = addressRepository.save(newAddr);
                existing.setAddress(newAddr);
            }
        }

        return warehouseRepository.save(existing);
    }

    public void delete(int id) {
        Warehouse warehouse = getById(id);
        warehouseRepository.delete(warehouse);
    }

    private void handleAddressOnCreate(Warehouse warehouse) {
        Address addr = warehouse.getAddress();
        if (addr == null) {
            return;
        }

        if (addr.getId() != 0) {
            Address existing = addressRepository.findById(addr.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            NOT_FOUND, "Адрес с ID=" + addr.getId() + " не найден"));
            warehouse.setAddress(existing);
        } else {
            Address created = addressRepository.save(addr);
            warehouse.setAddress(created);
        }
    }

    public List<WarehouseDrugDTO> getWarehouseDrugs(int warehouseId) {
        List<WarehouseDrug> warehouseDrugs = warehouseDrugRepository.findByWarehouseId(warehouseId);

        return warehouseDrugs.stream()
                .map(wd -> new WarehouseDrugDTO(
                        wd.getDrug().getId(),              // <-- добавили ID препарата
                        wd.getDrug().getName(),
                        wd.getDrug().getManufacturer(),
                        wd.getQuantity()
                ))
                .collect(Collectors.toList());
    }
}
