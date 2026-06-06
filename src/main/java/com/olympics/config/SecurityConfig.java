package com.olympics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final ClientRegistrationRepository clientRegistrationRepository;
    private final LoginSuccessHandler loginSuccessHandler;

    public SecurityConfig(ClientRegistrationRepository clientRegistrationRepository,
                          LoginSuccessHandler loginSuccessHandler) {
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.loginSuccessHandler = loginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .ignoringRequestMatchers("/api/**")
            )
            .authorizeHttpRequests(auth -> auth
                // Public pages
                .requestMatchers("/", "/public/**", "/css/**", "/js/**", "/images/**",
                                 "/olympics/medals", "/error/**", "/register",
                                 "/athletes", "/athletes/{id}", "/competitions",
                                 "/slalom/*/ranking", "/biathlon/*/ranking").permitAll()
                // REST API public read endpoints
                .requestMatchers("/api/athletes", "/api/athletes/**",
                                 "/api/competitions", "/api/competitions/**",
                                 "/api/slalom/*/results", "/api/slalom/*/ranking/**",
                                 "/api/biathlon/*/results", "/api/biathlon/*/ranking",
                                 "/api/olympics/**").permitAll()
                // Athlete profile
                .requestMatchers("/athletes/me", "/athletes/me/**").authenticated()
                // Admin only
                .requestMatchers("/competitions/new", "/competitions/*/edit",
                                 "/competitions/*/delete",
                                 "/slalom/*/run1/new", "/slalom/*/run1", "/slalom/*/run2/**",
                                 "/biathlon/*/result/new", "/biathlon/*/result",
                                 "/athletes/*/edit", "/athletes/*/delete").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService()))
                .successHandler(loginSuccessHandler)
                .failureUrl("/login?error=true")
            )
            .logout(logout -> logout
                .logoutSuccessHandler(oidcLogoutSuccessHandler())
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            );

        return http.build();
    }

    @Bean
    public OidcClientInitiatedLogoutSuccessHandler oidcLogoutSuccessHandler() {
        OidcClientInitiatedLogoutSuccessHandler handler =
                new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri("http://localhost:8080/");
        return handler;
    }

    @Bean
    public OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService() {
        OidcUserService delegate = new OidcUserService();
        return userRequest -> {
            OidcUser oidcUser = delegate.loadUser(userRequest);
            Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());

            List<String> roles = extractRoles(oidcUser);
            roles.stream()
                 .filter(r -> r.equals("ADMIN") || r.equals("ATHLETE"))
                 .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));

            System.out.println(">>> User: " + oidcUser.getPreferredUsername()
                    + " | Roles: " + roles + " | Authorities: " + authorities);

            return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
        };
    }

    private List<String> extractRoles(OidcUser user) {
        Map<String, Object> claims = user.getIdToken().getClaims();

        Object flatRoles = claims.get("roles");
        if (flatRoles instanceof List) {
            return ((List<?>) flatRoles).stream().map(Object::toString).collect(Collectors.toList());
        }

        Object realmAccess = claims.get("realm_access");
        if (realmAccess instanceof Map) {
            Object rolesObj = ((Map<?, ?>) realmAccess).get("roles");
            if (rolesObj instanceof List) {
                return ((List<?>) rolesObj).stream().map(Object::toString).collect(Collectors.toList());
            }
        }

        if (user.getUserInfo() != null) {
            Map<String, Object> uiClaims = user.getUserInfo().getClaims();
            Object uiRoles = uiClaims.get("roles");
            if (uiRoles instanceof List) {
                return ((List<?>) uiRoles).stream().map(Object::toString).collect(Collectors.toList());
            }
            Object uiRealmAccess = uiClaims.get("realm_access");
            if (uiRealmAccess instanceof Map) {
                Object rolesObj = ((Map<?, ?>) uiRealmAccess).get("roles");
                if (rolesObj instanceof List) {
                    return ((List<?>) rolesObj).stream().map(Object::toString).collect(Collectors.toList());
                }
            }
        }

        return Collections.emptyList();
    }
}
