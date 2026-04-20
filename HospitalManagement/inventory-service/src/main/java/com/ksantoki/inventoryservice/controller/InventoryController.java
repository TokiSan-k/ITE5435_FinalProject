package com.ksantoki.inventoryservice.controller;

import com.ksantoki.inventoryservice.model.Hospital;
import com.ksantoki.inventoryservice.model.Medicine;
import com.ksantoki.inventoryservice.repository.HospitalRepository;
import com.ksantoki.inventoryservice.repository.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InventoryController {

    private final HospitalRepository hospitalRepository;
    private final MedicineRepository medicineRepository;

    public InventoryController(HospitalRepository hospitalRepository, MedicineRepository medicineRepository) {
        this.hospitalRepository = hospitalRepository;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping("/hospitals")
    public List<Hospital> getHospitals() {
        return hospitalRepository.findAll();
    }

    @PostMapping("/hospitals")
    @ResponseStatus(HttpStatus.CREATED)
    public Hospital createHospital(@RequestBody Hospital hospital) {
        return hospitalRepository.save(hospital);
    }

    @PutMapping("/hospitals/{id}")
    public Hospital updateHospital(@PathVariable Integer id, @RequestBody Hospital updated) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found"));
        hospital.setHospitalName(updated.getHospitalName());
        hospital.setHospitalType(updated.getHospitalType());
        hospital.setHospitalAddress(updated.getHospitalAddress());
        hospital.setHospitalPlace(updated.getHospitalPlace());
        hospital.setHospitalDescription(updated.getHospitalDescription());
        return hospitalRepository.save(hospital);
    }

    @DeleteMapping("/hospitals/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHospital(@PathVariable Integer id) {
        hospitalRepository.deleteById(id);
    }

    @GetMapping("/medicines")
    public List<Medicine> getMedicines() {
        return medicineRepository.findAll();
    }

    @PostMapping("/medicines")
    @ResponseStatus(HttpStatus.CREATED)
    public Medicine createMedicine(@RequestBody Medicine medicine) {
        return medicineRepository.save(medicine);
    }
}
