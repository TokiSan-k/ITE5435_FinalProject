package com.ksantoki.gatewayservice.controller;

import com.ksantoki.gatewayservice.config.GatewayServiceUrls;
import com.ksantoki.gatewayservice.dto.AuthResponse;
import com.ksantoki.gatewayservice.dto.LoginRequest;
import com.ksantoki.gatewayservice.dto.PatientDto;
import com.ksantoki.gatewayservice.dto.RegisterRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Controller
public class AuthController {

    private final RestTemplate restTemplate;
    private final GatewayServiceUrls urls;

    public AuthController(RestTemplate restTemplate, GatewayServiceUrls urls) {
        this.restTemplate = restTemplate;
        this.urls = urls;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest("", ""));
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequest loginRequest, HttpSession session, Model model) {
        try {
            AuthResponse response = restTemplate.postForObject(
                    urls.identity() + "/api/auth/login",
                    loginRequest,
                    AuthResponse.class
            );
            if (response == null) {
                throw new IllegalStateException("No response from identity service");
            }
            session.setAttribute("userId", response.userId());
            session.setAttribute("username", response.username());
            session.setAttribute("role", response.role());
            session.removeAttribute("doctorId");
            session.removeAttribute("patientId");
            return switch (response.role()) {
                case "ADMIN" -> "redirect:/admin/dashboard";
                case "DOCTOR" -> "redirect:/doctor/dashboard";
                default -> "redirect:/patient/dashboard";
            };
        } catch (Exception ex) {
            model.addAttribute("error", "Invalid username/password");
            model.addAttribute("loginRequest", loginRequest);
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest("", "", "", "", "", "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterRequest registerRequest, Model model) {
        try {
            AuthResponse auth = restTemplate.postForObject(
                    urls.identity() + "/api/auth/register",
                    registerRequest,
                    AuthResponse.class
            );
            if (auth == null || auth.userId() == null) {
                throw new IllegalStateException("No user id from identity service");
            }
            try {
                LocalDate dob = null;
                if (registerRequest.dob() != null && !registerRequest.dob().isBlank()) {
                    dob = LocalDate.parse(registerRequest.dob());
                }
                String fullName = registerRequest.fullName() != null && !registerRequest.fullName().isBlank()
                        ? registerRequest.fullName()
                        : registerRequest.username();
                PatientDto patient = new PatientDto(
                        null,
                        auth.userId(),
                        fullName,
                        registerRequest.mobile(),
                        dob,
                        registerRequest.address()
                );
                restTemplate.postForObject(urls.medical() + "/api/patients", patient, PatientDto.class);
            } catch (Exception medicalEx) {
                model.addAttribute("error", "Login account was created, but the patient profile could not be saved. "
                        + "Please contact an administrator.");
                model.addAttribute("registerRequest", registerRequest);
                return "auth/register";
            }
            return "redirect:/login";
        } catch (Exception ex) {
            model.addAttribute("error", "Unable to register. Username/email may already exist.");
            model.addAttribute("registerRequest", registerRequest);
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
