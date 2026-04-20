package com.ksantoki.gatewayservice.service;

import com.ksantoki.gatewayservice.config.GatewayServiceUrls;
import com.ksantoki.gatewayservice.dto.DoctorDto;
import com.ksantoki.gatewayservice.dto.PatientDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class MedicalProfileResolver {

    private static final String SESSION_DOCTOR_ID = "doctorId";
    private static final String SESSION_PATIENT_ID = "patientId";

    private final RestTemplate restTemplate;
    private final GatewayServiceUrls urls;

    public MedicalProfileResolver(RestTemplate restTemplate, GatewayServiceUrls urls) {
        this.restTemplate = restTemplate;
        this.urls = urls;
    }

    public Optional<Integer> resolveDoctorId(HttpSession session) {
        Object cached = session.getAttribute(SESSION_DOCTOR_ID);
        if (cached instanceof Integer id) {
            return Optional.of(id);
        }
        if (!(session.getAttribute("userId") instanceof Integer userId)) {
            return Optional.empty();
        }
        try {
            DoctorDto doctor = restTemplate.getForObject(
                    urls.medical() + "/api/doctors/by-user/" + userId,
                    DoctorDto.class
            );
            if (doctor == null || doctor.doctorId() == null) {
                return Optional.empty();
            }
            session.setAttribute(SESSION_DOCTOR_ID, doctor.doctorId());
            return Optional.of(doctor.doctorId());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw e;
        }
    }

    public Optional<Integer> resolvePatientId(HttpSession session) {
        Object cached = session.getAttribute(SESSION_PATIENT_ID);
        if (cached instanceof Integer id) {
            return Optional.of(id);
        }
        if (!(session.getAttribute("userId") instanceof Integer userId)) {
            return Optional.empty();
        }
        try {
            PatientDto patient = restTemplate.getForObject(
                    urls.medical() + "/api/patients/by-user/" + userId,
                    PatientDto.class
            );
            if (patient == null || patient.patientId() == null) {
                return Optional.empty();
            }
            session.setAttribute(SESSION_PATIENT_ID, patient.patientId());
            return Optional.of(patient.patientId());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw e;
        }
    }
}
