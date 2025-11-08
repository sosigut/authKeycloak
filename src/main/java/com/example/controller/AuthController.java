package com.example.controller;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class AuthController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/home")
    public String homeAuthenticated(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if (principal != null) {
            String username = principal.getAttribute("preferred_username");
            String email = principal.getAttribute("email");
            String firstName = principal.getAttribute("given_name");
            String lastName = principal.getAttribute("family_name");

            model.addAttribute("username", username);
            model.addAttribute("email", email != null ? email : "Не указан");
            model.addAttribute("firstName", firstName != null ? firstName : "Не указано");
            model.addAttribute("lastName", lastName != null ? lastName : "Не указано");

            // Получаем всех пользователей из Keycloak
            List<UserRepresentation> allUsers = getAllUsersFromKeycloak();

            // Создаем DTO для отображения пользователей
            List<UserDisplay> userDisplays = allUsers.stream()
                    .map(user -> new UserDisplay(
                            user.getUsername(),
                            user.getEmail(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.isEnabled(),
                            formatTimestamp(user.getCreatedTimestamp())
                    ))
                    .collect(Collectors.toList());

            model.addAttribute("allUsers", userDisplays);
        }
        return "home";
    }

    private List<UserRepresentation> getAllUsersFromKeycloak() {
        try {
            Keycloak keycloak = KeycloakBuilder.builder()
                    .serverUrl("http://localhost:8081")
                    .realm("master")
                    .username("admin")
                    .password("admin")
                    .clientId("admin-cli")
                    .build();

            return keycloak.realm("myrealm").users().list();
        } catch (Exception e) {
            System.err.println("Error fetching users from Keycloak: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    private String formatTimestamp(Long timestamp) {
        if (timestamp == null) {
            return "Не указана";
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
            return sdf.format(new Date(timestamp));
        } catch (Exception e) {
            return "Ошибка формата";
        }
    }

    // Внутренний класс для отображения пользователей
    public static class UserDisplay {
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private boolean enabled;
        private String createdDate;

        public UserDisplay(String username, String email, String firstName, String lastName, boolean enabled, String createdDate) {
            this.username = username != null ? username : "Не указан";
            this.email = email != null ? email : "Не указан";
            this.firstName = firstName != null ? firstName : "Не указано";
            this.lastName = lastName != null ? lastName : "Не указано";
            this.enabled = enabled;
            this.createdDate = createdDate;
        }

        // Getters
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public boolean isEnabled() { return enabled; }
        public String getCreatedDate() { return createdDate; }
    }
}