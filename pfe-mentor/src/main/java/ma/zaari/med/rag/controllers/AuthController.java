package ma.zaari.med.rag.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sert à la connexion du front : renvoie l'utilisateur authentifié et son rôle. */
@RestController
@RequestMapping("api/auth")
public class AuthController {

    public record Me(String username, String role) { }

    @GetMapping("me")
    public Me me(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return new Me(authentication.getName(), admin ? "admin" : "user");
    }
}
