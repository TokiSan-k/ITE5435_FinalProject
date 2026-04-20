package com.ksantoki.inventoryservice.repository;

import com.ksantoki.inventoryservice.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Integer> {
}
