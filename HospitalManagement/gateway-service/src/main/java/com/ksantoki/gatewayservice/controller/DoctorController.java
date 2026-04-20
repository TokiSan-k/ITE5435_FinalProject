package com.ksantoki.gatewayservice.controller;

import com.ksantoki.gatewayservice.config.GatewayServiceUrls;
import com.ksantoki.gatewayservice.dto.AppointmentDto;
import com.ksantoki.gatewayservice.dto.AppointmentMedicineDto;
import com.ksantoki.gatewayservice.dto.MedicineDto;
import com.ksantoki.gatewayservice.service.MedicalProfileResolver;
import com.ksantoki.gatewayservice.web.SessionAuthorization;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
public class DoctorController {

    private final RestTemplate restTemplate;
    private final GatewayServiceUrls urls;
    private final SessionAuthorization sessionAuthorization;
    private final MedicalProfileResolver medicalProfileResolver;

    public DoctorController(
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

    @GetMapping("/doctor/dashboard")
    public String doctorDashboard(HttpSession session, Model model) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "DOCTOR");
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("username", session.getAttribute("username"));
        return "doctor/dashboard";
    }

    @GetMapping("/doctor/appointments")
    public String doctorAppointments(
            HttpSession session,
            Model model,
            @RequestParam(value = "error", required = false) String error
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "DOCTOR");
        if (redirect != null) {
            return redirect;
        }
        if ("denied".equals(error)) {
            model.addAttribute("error", "You do not have access to that appointment.");
        }
        Optional<Integer> doctorId = medicalProfileResolver.resolveDoctorId(session);
        if (doctorId.isEmpty()) {
            model.addAttribute("appointments", List.<AppointmentDto>of());
            model.addAttribute("profileMissing", true);
            return "doctor/appointments";
        }
        AppointmentDto[] appointments = restTemplate.getForObject(
                urls.medical() + "/api/appointments/doctor/" + doctorId.get(),
                AppointmentDto[].class
        );
        model.addAttribute("appointments", appointments == null ? List.of() : Arrays.asList(appointments));
        model.addAttribute("profileMissing", false);
        return "doctor/appointments";
    }

    @GetMapping("/doctor/appointments/{appointmentId}")
    public String doctorAppointmentDetail(
            HttpSession session,
            @PathVariable Integer appointmentId,
            Model model
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "DOCTOR");
        if (redirect != null) {
            return redirect;
        }
        Optional<Integer> doctorId = medicalProfileResolver.resolveDoctorId(session);
        if (doctorId.isEmpty()) {
            return "redirect:/doctor/appointments";
        }
        AppointmentDto appointment = restTemplate.getForObject(
                urls.medical() + "/api/appointments/" + appointmentId,
                AppointmentDto.class
        );
        if (appointment == null || !doctorId.get().equals(appointment.doctorId())) {
            return "redirect:/doctor/appointments?error=denied";
        }
        AppointmentMedicineDto[] medicines = restTemplate.getForObject(
                urls.medical() + "/api/appointments/" + appointmentId + "/medicines",
                AppointmentMedicineDto[].class
        );
        MedicineDto[] catalogue = restTemplate.getForObject(urls.inventory() + "/api/medicines", MedicineDto[].class);
        model.addAttribute("appointment", appointment);
        model.addAttribute("medicines", medicines == null ? List.of() : Arrays.asList(medicines));
        model.addAttribute("medicineCatalogue", catalogue == null ? List.of() : Arrays.asList(catalogue));
        return "doctor/appointment-detail";
    }

    @PostMapping("/doctor/appointments/{appointmentId}/prescribe")
    public String prescribe(
            HttpSession session,
            @PathVariable Integer appointmentId,
            @RequestParam Integer medicineId,
            @RequestParam(required = false) String dosage,
            @RequestParam(required = false) String duration,
            @RequestParam(required = false) String notes
    ) {
        String redirect = sessionAuthorization.redirectUnlessRole(session, "DOCTOR");
        if (redirect != null) {
            return redirect;
        }
        Optional<Integer> doctorId = medicalProfileResolver.resolveDoctorId(session);
        if (doctorId.isEmpty()) {
            return "redirect:/doctor/appointments";
        }
        AppointmentDto appointment = restTemplate.getForObject(
                urls.medical() + "/api/appointments/" + appointmentId,
                AppointmentDto.class
        );
        if (appointment == null || !doctorId.get().equals(appointment.doctorId())) {
            return "redirect:/doctor/appointments?error=denied";
        }
        AppointmentMedicineDto body = new AppointmentMedicineDto(null, appointmentId, medicineId, dosage, duration, notes);
        restTemplate.postForObject(
                urls.medical() + "/api/appointments/" + appointmentId + "/medicines",
                body,
                AppointmentMedicineDto.class
        );
        return "redirect:/doctor/appointments/" + appointmentId;
    }
}
