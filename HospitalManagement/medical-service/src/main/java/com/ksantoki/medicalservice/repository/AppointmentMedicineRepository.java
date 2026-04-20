package com.ksantoki.medicalservice.repository;

import com.ksantoki.medicalservice.model.AppointmentMedicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentMedicineRepository extends JpaRepository<AppointmentMedicine, Integer> {
    List<AppointmentMedicine> findByAppointmentId(Integer appointmentId);
}
