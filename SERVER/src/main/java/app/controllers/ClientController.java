package app.controllers;

import app.entities.Client;
import app.services.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Получить всех клиентов
    @GetMapping
    public List<Client> getAll() {
        return clientService.getAll();
    }

    // Получить одного клиента
    @GetMapping("/{id}")
    public Client getById(@PathVariable int id) {
        return clientService.getById(id);
    }

    // Создать клиента
    @PostMapping
    public Client create(@RequestBody Client client) {
        return clientService.create(client);
    }

    // Обновить клиента
    @PutMapping("/{id}")
    public Client update(@PathVariable int id,
                         @RequestBody Client client) {
        return clientService.update(id, client);
    }

    // Удалить клиента
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
