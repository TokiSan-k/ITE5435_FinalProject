package com.ksantoki.inventoryservice.repository;

import com.ksantoki.inventoryservice.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Integer> {
}
