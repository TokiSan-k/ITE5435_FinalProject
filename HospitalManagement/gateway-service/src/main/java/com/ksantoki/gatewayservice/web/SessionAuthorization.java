package com.ksantoki.gatewayservice.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class SessionAuthorization {

    /**
     * @return {@code null} if the session has the given role; otherwise a redirect view name to login.
     */
    public String redirectUnlessRole(HttpSession session, String role) {
        Object currentRole = session.getAttribute("role");
        if (currentRole == null || !role.equals(currentRole.toString())) {
            return "redirect:/login";
        }
        return null;
    }
}
