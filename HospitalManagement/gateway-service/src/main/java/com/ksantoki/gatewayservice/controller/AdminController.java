package com.ksantoki.gatewayservice.controller;

import com.ksantoki.gatewayservice.config.GatewayServiceUrls;
import com.ksantoki.gatewayservice.dto.AppointmentDto;
import com.ksantoki.gatewayservice.dto.AuthResponse;
import com.ksantoki.gatewayservice.dto.DoctorDto;
import com.ksantoki.gatewayservice.dto.HospitalDto;
import com.ksantoki.gatewayservice.dto.MedicineDto;
import com.ksantoki.gatewayservice.dto.PatientDto;
import com.ksantoki.gatewayservice.web.SessionAuthorization;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@Controller
public class AdminController {

    private static final DateTimeFormatter APPOINTMENT_DATETIME_INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final RestTemplate restTemplate;
    private final GatewayServiceUrls urls;
    private final SessionAuthorization sessionAuthorization;

    public AdminController(RestTemplate restTemplate, GatewayServiceUrls urls, SessionAuthorization sessionAuthorization) {
        this.restTemplate = restTemplate;
        this.urls = urls;
        this.sessionAuthorization = sessionAuthorization;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("username", session.getAttribute("username"));
        return "admin/dashboard";
    }

    @GetMapping("/admin/hospitals")
    public String hospitals(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        HospitalDto[] hospitals = restTemplate.getForObject(urls.inventory() + "/api/hospitals", HospitalDto[].class);
        model.addAttribute("hospitals", hospitals == null ? List.of() : Arrays.asList(hospitals));
        return "admin/hospitals";
    }

    @PostMapping("/admin/hospitals/add")
    public String addHospital(HttpSession session, @ModelAttribute HospitalDto hospital) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        restTemplate.postForObject(urls.inventory() + "/api/hospitals", hospital, HospitalDto.class);
        return "redirect:/admin/hospitals";
    }

    @GetMapping("/admin/medicines")
    public String medicines(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        MedicineDto[] medicines = restTemplate.getForObject(urls.inventory() + "/api/medicines", MedicineDto[].class);
        model.addAttribute("medicines", medicines == null ? List.of() : Arrays.asList(medicines));
        return "admin/medicines";
    }

    @PostMapping("/admin/medicines/add")
    public String addMedicine(HttpSession session, @ModelAttribute MedicineDto medicine) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        restTemplate.postForObject(urls.inventory() + "/api/medicines", medicine, MedicineDto.class);
        return "redirect:/admin/medicines";
    }

    @GetMapping("/admin/doctors")
    public String doctors(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        DoctorDto[] doctors = restTemplate.getForObject(urls.medical() + "/api/doctors", DoctorDto[].class);
        HospitalDto[] hospitals = restTemplate.getForObject(urls.inventory() + "/api/hospitals", HospitalDto[].class);
        model.addAttribute("doctors", doctors == null ? List.of() : Arrays.asList(doctors));
        model.addAttribute("hospitals", hospitals == null ? List.of() : Arrays.asList(hospitals));
        return "admin/doctors";
    }

    @PostMapping("/admin/doctors/add")
    public String addDoctor(
            HttpSession session,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            @RequestParam Integer hospitalId,
            @RequestParam String fullName,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String mobile
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        String createUserUrl = UriComponentsBuilder.fromUriString(urls.identity() + "/api/users/create")
                .queryParam("username", username)
                .queryParam("password", password)
                .queryParam("email", email)
                .queryParam("role", "DOCTOR")
                .encode()
                .toUriString();
        ResponseEntity<AuthResponse> createUserResponse = restTemplate.exchange(
                createUserUrl,
                HttpMethod.POST,
                HttpEntity.EMPTY,
                AuthResponse.class
        );
        AuthResponse body = createUserResponse.getBody();
        if (body == null) {
            return "redirect:/admin/doctors";
        }
        DoctorDto doctor = new DoctorDto(null, body.userId(), hospitalId, fullName, specialization, mobile);
        restTemplate.postForObject(urls.medical() + "/api/doctors", doctor, DoctorDto.class);
        return "redirect:/admin/doctors";
    }

    @GetMapping("/admin/appointments")
    public String appointments(
            HttpSession session,
            Model model,
            @RequestParam(value = "error", required = false) String error
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        if ("create".equals(error)) {
            model.addAttribute("error", "Could not create the appointment. Check all fields and try again.");
        }
        AppointmentDto[] appointments = restTemplate.getForObject(urls.medical() + "/api/appointments", AppointmentDto[].class);
        PatientDto[] patients = restTemplate.getForObject(urls.medical() + "/api/patients", PatientDto[].class);
        DoctorDto[] doctors = restTemplate.getForObject(urls.medical() + "/api/doctors", DoctorDto[].class);
        model.addAttribute("appointments", appointments == null ? List.of() : Arrays.asList(appointments));
        model.addAttribute("patients", patients == null ? List.of() : Arrays.asList(patients));
        model.addAttribute("doctors", doctors == null ? List.of() : Arrays.asList(doctors));
        return "admin/appointments";
    }

    @PostMapping("/admin/appointments/add")
    public String addAppointment(
            HttpSession session,
            @RequestParam Integer patientId,
            @RequestParam Integer doctorId,
            @RequestParam String appointmentDateTime,
            @RequestParam(required = false) String appointmentType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String status
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "ADMIN");
        if (redirect != null) {
            return redirect;
        }
        try {
            LocalDateTime at = parseAppointmentDateTime(appointmentDateTime);
            String resolvedStatus = (status == null || status.isBlank()) ? "SCHEDULED" : status;
            AppointmentDto body = new AppointmentDto(
                    null,
                    patientId,
                    doctorId,
                    at,
                    appointmentType,
                    null,
                    description,
                    resolvedStatus
            );
            restTemplate.postForObject(urls.medical() + "/api/appointments", body, AppointmentDto.class);
        } catch (Exception ex) {
            return "redirect:/admin/appointments?error=create";
        }
        return "redirect:/admin/appointments";
    }

    private static LocalDateTime parseAppointmentDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("appointmentDateTime required");
        }
        try {
            return LocalDateTime.parse(raw, APPOINTMENT_DATETIME_INPUT);
        } catch (DateTimeParseException ignored) {
            return LocalDateTime.parse(raw);
        }
    }
}
