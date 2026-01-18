package me.kmathers.kmauth.controller;

import jakarta.validation.Valid;
import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.User;
import me.kmathers.kmauth.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Web UI controller for registration and account management.
 */
@Controller
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);

    private final UserService userService;
    private final KmAuthProperties properties;

    public WebController(UserService userService, KmAuthProperties properties) {
        this.userService = userService;
        this.properties = properties;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("serverName", properties.getServerName());
        model.addAttribute("requireInvite", properties.isRequireInvite());
        model.addAttribute("allowMicrosoftAuth", properties.isAllowMicrosoftAuth());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationForm form, Model model) {
        try {
            User user = userService.registerUser(
                    form.getUsername(),
                    form.getPassword(),
                    form.getEmail(),
                    form.getPlayerName(),
                    form.getInviteCode()
            );

            model.addAttribute("success", true);
            model.addAttribute("username", user.getUsername());
            return "register-success";

        } catch (AuthException e) {
            log.warn("Registration failed for user '{}': {}", form.getUsername(), e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("serverName", properties.getServerName());
            model.addAttribute("requireInvite", properties.isRequireInvite());
            model.addAttribute("allowMicrosoftAuth", properties.isAllowMicrosoftAuth());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("serverName", properties.getServerName());
        model.addAttribute("allowMicrosoftAuth", properties.isAllowMicrosoftAuth());
        return "login";
    }

    /* ===================== */
    /* Form DTO              */
    /* ===================== */

    public static class RegistrationForm {

        private String username;
        private String password;
        private String email;
        private String playerName;
        private String inviteCode;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPlayerName() {
            return playerName;
        }

        public void setPlayerName(String playerName) {
            this.playerName = playerName;
        }

        public String getInviteCode() {
            return inviteCode;
        }

        public void setInviteCode(String inviteCode) {
            this.inviteCode = inviteCode;
        }
    }
}
