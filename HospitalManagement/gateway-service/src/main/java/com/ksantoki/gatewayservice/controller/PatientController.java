package com.ksantoki.gatewayservice.controller;

import com.ksantoki.gatewayservice.config.GatewayServiceUrls;
import com.ksantoki.gatewayservice.dto.AppointmentDto;
import com.ksantoki.gatewayservice.dto.AppointmentMedicineDto;
import com.ksantoki.gatewayservice.service.MedicalProfileResolver;
import com.ksantoki.gatewayservice.web.SessionAuthorization;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
public class PatientController {

    private final RestTemplate restTemplate;
    private final GatewayServiceUrls urls;
    private final SessionAuthorization sessionAuthorization;
    private final MedicalProfileResolver medicalProfileResolver;

    public PatientController(
            RestTemplate restTemplate,
            GatewayServiceUrls urls,
            SessionAuthorization sessionAuthorization,
            MedicalProfileResolver medicalProfileResolver
    ) {
        this.restTemplate = restTemplate;
        this.urls = urls;
        this.sessionAuthorization = sessionAuthorization;
        this.medicalProfileResolver = medicalProfileResolver;
    }

    @GetMapping("/patient/dashboard")
    public String patientDashboard(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "PATIENT");
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("username", session.getAttribute("username"));
        return "patient/dashboard";
    }

    @GetMapping("/patient/appointments")
    public String patientAppointments(
            HttpSession session,
            Model model,
            @RequestParam(value = "error", required = false) String error
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "PATIENT");
        if (redirect != null) {
            return redirect;
        }
        if ("denied".equals(error)) {
            model.addAttribute("error", "You do not have access to that appointment.");
        }
        Optional<Integer> patientId = medicalProfileResolver.resolvePatientId(session);
        if (patientId.isEmpty()) {
            model.addAttribute("appointments", List.<AppointmentDto>of());
            model.addAttribute("profileMissing", true);
            return "patient/appointments";
        }
        AppointmentDto[] appointments = restTemplate.getForObject(
                urls.medical() + "/api/appointments/patient/" + patientId.get(),
                AppointmentDto[].class
        );
        model.addAttribute("appointments", appointments == null ? List.of() : Arrays.asList(appointments));
        model.addAttribute("profileMissing", false);
        return "patient/appointments";
    }

    @GetMapping("/patient/appointments/{appointmentId}")
    public String appointmentDetail(HttpSession session, @PathVariable Integer appointmentId, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "PATIENT");
        if (redirect != null) {
            return redirect;
        }
        Optional<Integer> patientId = medicalProfileResolver.resolvePatientId(session);
        if (patientId.isEmpty()) {
            return "redirect:/patient/appointments";
        }
        AppointmentDto appointment = restTemplate.getForObject(
                urls.medical() + "/api/appointments/" + appointmentId,
                AppointmentDto.class
        );
        if (appointment == null || !patientId.get().equals(appointment.patientId())) {
            return "redirect:/patient/appointments?error=denied";
        }
        AppointmentMedicineDto[] medicines = restTemplate.getForObject(
                urls.medical() + "/api/appointments/" + appointmentId + "/medicines",
                AppointmentMedicineDto[].class
        );
        model.addAttribute("appointment", appointment);
        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("medicines", medicines == null ? List.of() : Arrays.asList(medicines));
        return "patient/appointment-detail";
    }
}
