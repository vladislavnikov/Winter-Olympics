package com.olympics.service;

import com.olympics.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class KeycloakAdminService {

    @Value("${spring.security.oauth2.client.provider.keycloak.issuer-uri}")
    private String issuerUri;

    @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.keycloak.client-secret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getBaseUrl() {
        // http://localhost:8180/realms/winter-olympics -> http://localhost:8180
        return issuerUri.replaceAll("/realms/.*", "");
    }

    private String getRealm() {
        // Extract realm name from issuer URI
        String[] parts = issuerUri.split("/realms/");
        return parts.length > 1 ? parts[1] : "master";
    }

    private String getAdminToken() {
        String tokenUrl = getBaseUrl() + "/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    tokenUrl, new HttpEntity<>(body, headers), Map.class);
            if (response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }
        } catch (Exception e) {
            //todo
        }

        tokenUrl = issuerUri + "/protocol/openid-connect/token";
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    tokenUrl, new HttpEntity<>(body, headers), Map.class);
            if (response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }
        } catch (Exception e) {
            throw new BusinessException("Cannot connect to Keycloak: " + e.getMessage());
        }
        throw new BusinessException("Failed to get admin token");
    }

    public void createUser(String username, String email, String password, String role) {
        String adminToken = getAdminToken();
        String usersUrl = getBaseUrl() + "/admin/realms/" + getRealm() + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("username", username);
        userMap.put("email", email);
        userMap.put("enabled", true);
        userMap.put("emailVerified", true);

        // Set credentials
        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", password);
        credential.put("temporary", false);
        userMap.put("credentials", List.of(credential));

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(
                    usersUrl, new HttpEntity<>(userMap, headers), Void.class);

            if (response.getStatusCode() == HttpStatus.CREATED) {
                // Get user ID from Location header
                String location = response.getHeaders().getFirst("Location");
                if (location != null) {
                    String userId = location.substring(location.lastIndexOf('/') + 1);
                    assignRole(userId, role, adminToken);
                }
            }
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new BusinessException("Username or email already exists");
            }
            throw new BusinessException("Failed to create user: " + e.getMessage());
        }
    }

    private void assignRole(String userId, String roleName, String adminToken) {
        try {
            // Get role ID
            String rolesUrl = getBaseUrl() + "/admin/realms/" + getRealm() + "/roles/" + roleName;
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);

            ResponseEntity<Map> roleResponse = restTemplate.exchange(
                    rolesUrl, HttpMethod.GET, new HttpEntity<>(headers), Map.class);

            if (roleResponse.getBody() != null) {
                // Assign role to user
                String assignUrl = getBaseUrl() + "/admin/realms/" + getRealm()
                        + "/users/" + userId + "/role-mappings/realm";
                headers.setContentType(MediaType.APPLICATION_JSON);
                restTemplate.postForEntity(assignUrl,
                        new HttpEntity<>(List.of(roleResponse.getBody()), headers), Void.class);
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not assign role " + roleName + ": " + e.getMessage());
        }
    }
}
