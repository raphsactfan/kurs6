package app.services;

import app.dao.AddressRepository;
import app.dao.ClientRepository;
import app.entities.Address;
import app.entities.Client;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final AddressRepository addressRepository;

    public ClientService(ClientRepository clientRepository,
                         AddressRepository addressRepository) {
        this.clientRepository = clientRepository;
        this.addressRepository = addressRepository;
    }

    public List<Client> getAll() {
        return clientRepository.findAll();
    }

    public Client getById(int id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Клиент с ID=" + id + " не найден"));
    }

    public Client create(Client client) {
        handleAddressOnCreate(client);
        return clientRepository.save(client);
    }

    public Client update(int id, Client updated) {
        Client existing = getById(id);

        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());

        Address updatedAddr = updated.getAddress();

        if (updatedAddr == null) {
            // отвязать адрес
            existing.setAddress(null);
        } else {
            if (updatedAddr.getId() != 0) {
                // редактируем существующий адрес
                Address addrEntity = addressRepository.findById(updatedAddr.getId())
                        .orElseThrow(() -> new ResponseStatusException(
                                NOT_FOUND, "Адрес с ID=" + updatedAddr.getId() + " не найден"));

                addrEntity.setCountry(updatedAddr.getCountry());
                addrEntity.setCity(updatedAddr.getCity());
                addrEntity.setStreet(updatedAddr.getStreet());

                addressRepository.save(addrEntity);
                existing.setAddress(addrEntity);
            } else {
                // пришёл адрес без id - создаём новый
                Address newAddr = new Address();
                newAddr.setCountry(updatedAddr.getCountry());
                newAddr.setCity(updatedAddr.getCity());
                newAddr.setStreet(updatedAddr.getStreet());

                newAddr = addressRepository.save(newAddr);
                existing.setAddress(newAddr);
            }
        }

        return clientRepository.save(existing);
    }

    public void delete(int id) {
        Client client = getById(id);
        clientRepository.delete(client);
    }

    private void handleAddressOnCreate(Client client) {
        Address addr = client.getAddress();
        if (addr == null) {
            return;
        }

        if (addr.getId() != 0) {
            Address existing = addressRepository.findById(addr.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            NOT_FOUND, "Адрес с ID=" + addr.getId() + " не найден"));
            client.setAddress(existing);
        } else {
            Address created = addressRepository.save(addr);
            client.setAddress(created);
        }
    }
}
