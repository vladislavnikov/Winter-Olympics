package com.olympics.config;

import com.olympics.dto.AthleteDTO;
import com.olympics.entity.UserRole;
import com.olympics.service.AthleteService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AthleteService athleteService;

    public LoginSuccessHandler(AthleteService athleteService) {
        super("/");
        this.athleteService = athleteService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            String keycloakId = oidcUser.getSubject();
            AthleteDTO existing = athleteService.findByKeycloakId(keycloakId);

            if (existing == null) {
                UserRole role = authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(a -> a.equals("ROLE_ADMIN") || a.equals("ROLE_ATHLETE"))
                        .findFirst()
                        .map(a -> UserRole.valueOf(a.replace("ROLE_", "")))
                        .orElse(UserRole.ATHLETE);

                AthleteDTO newAthlete = new AthleteDTO();
                newAthlete.setKeycloakUserId(keycloakId);
                newAthlete.setName(
                        oidcUser.getFullName() != null && !oidcUser.getFullName().isBlank()
                                ? oidcUser.getFullName()
                                : oidcUser.getPreferredUsername()
                );
                newAthlete.setCountry("Unknown");
                newAthlete.setUserRole(role);
                athleteService.saveBasic(newAthlete);
                System.out.println(">>> Auto-created record for: "
                        + oidcUser.getPreferredUsername() + " | Role: " + role);
            }
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
