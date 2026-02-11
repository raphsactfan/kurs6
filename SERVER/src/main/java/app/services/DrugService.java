package app.services;

import app.dao.DrugRepository;
import app.entities.Drug;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DrugService {

    @Autowired
    private DrugRepository drugRepository;

    // Получение всех препаратов
    public List<Drug> getAllDrugs() {
        return drugRepository.findAll();
    }

    // Получение препарата по ID
    public Optional<Drug> getDrugById(int id) {
        return drugRepository.findById(id);
    }

    // Создание нового препарата
    public Drug addDrug(Drug drug) {
        return drugRepository.save(drug);
    }

    // Обновление существующего препарата
    public Drug updateDrug(int id, Drug updatedDrug) {
        Optional<Drug> existingDrug = drugRepository.findById(id);
        if (existingDrug.isPresent()) {
            Drug drug = existingDrug.get();
            drug.setName(updatedDrug.getName());
            drug.setManufacturer(updatedDrug.getManufacturer());
            drug.setExpirationDate(updatedDrug.getExpirationDate());
            return drugRepository.save(drug);
        } else {
            throw new RuntimeException("Препарат не найден: " + id);
        }
    }

    // Удаление препарата
    public void deleteDrug(int id) {
        drugRepository.deleteById(id);
    }
}
