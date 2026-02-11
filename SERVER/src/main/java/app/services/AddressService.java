package app.services;

import app.dao.AddressRepository;
import app.entities.Address;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public List<Address> getAll() {
        return addressRepository.findAll();
    }

    public Address getById(int id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Адрес с ID=" + id + " не найден"));
    }

    public Address save(Address a) {
        return addressRepository.save(a);
    }

    public Address update(int id, Address updated) {
        Address existing = getById(id);

        existing.setCountry(updated.getCountry());
        existing.setCity(updated.getCity());
        existing.setStreet(updated.getStreet());

        return addressRepository.save(existing);
    }

    public void delete(int id) {
        Address existing = getById(id);
        addressRepository.delete(existing);
    }
}
