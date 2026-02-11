package app.services;

import app.dao.AddressRepository;
import app.dao.SupplierRepository;
import app.entities.Address;
import app.entities.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final AddressRepository addressRepository;

    public SupplierService(SupplierRepository supplierRepository,
                           AddressRepository addressRepository) {
        this.supplierRepository = supplierRepository;
        this.addressRepository = addressRepository;
    }

    public List<Supplier> getAll() {
        return supplierRepository.findAll();
    }

    public Supplier getById(int id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Поставщик с ID=" + id + " не найден"));
    }

    public Supplier create(Supplier supplier) {
        handleAddressOnCreate(supplier);
        return supplierRepository.save(supplier);
    }

    public Supplier update(int id, Supplier updated) {
        Supplier existing = getById(id);

        existing.setName(updated.getName());
        existing.setContactPerson(updated.getContactPerson());
        existing.setPhone(updated.getPhone());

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

        return supplierRepository.save(existing);
    }

    public void delete(int id) {
        Supplier supplier = getById(id);
        supplierRepository.delete(supplier);
    }

    private void handleAddressOnCreate(Supplier supplier) {
        Address addr = supplier.getAddress();
        if (addr == null) {
            return;
        }

        if (addr.getId() != 0) {
            Address existing = addressRepository.findById(addr.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            NOT_FOUND, "Адрес с ID=" + addr.getId() + " не найден"));
            supplier.setAddress(existing);
        } else {
            Address created = addressRepository.save(addr);
            supplier.setAddress(created);
        }
    }
}
