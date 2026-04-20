package com.ksantoki.medicalservice.controller;

import com.ksantoki.medicalservice.model.Appointment;
import com.ksantoki.medicalservice.model.AppointmentMedicine;
import com.ksantoki.medicalservice.repository.AppointmentMedicineRepository;
import com.ksantoki.medicalservice.repository.AppointmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMedicineRepository appointmentMedicineRepository;

    public AppointmentController(
            AppointmentRepository appointmentRepository,
            AppointmentMedicineRepository appointmentMedicineRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.appointmentMedicineRepository = appointmentMedicineRepository;
    }

    @GetMapping
    public List<Appointment> getAppointments() {
        return appointmentRepository.findAll();
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Appointment> getDoctorAppointments(@PathVariable Integer doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getPatientAppointments(@PathVariable Integer patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<Appointment> getAppointment(@PathVariable Integer appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment createAppointment(@RequestBody Appointment appointment) {
        if (appointment.getAppointmentNumber() == null || appointment.getAppointmentNumber().isBlank()) {
            appointment.setAppointmentNumber("APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("SCHEDULED");
        }
        return appointmentRepository.save(appointment);
    }

    @PostMapping("/{appointmentId}/medicines")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentMedicine prescribeMedicine(
            @PathVariable Integer appointmentId,
            @RequestBody AppointmentMedicine prescription
    ) {
        prescription.setAppointmentId(appointmentId);
        return appointmentMedicineRepository.save(prescription);
    }

    @GetMapping("/{appointmentId}/medicines")
    public List<AppointmentMedicine> getAppointmentMedicines(@PathVariable Integer appointmentId) {
        return appointmentMedicineRepository.findByAppointmentId(appointmentId);
    }
}
