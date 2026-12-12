package ma.zaari.med.rag.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ma.zaari.med.rag.entities.AppUser;
import ma.zaari.med.rag.repositories.UserRepository;

/** Gestion des utilisateurs (réservée à l'ADMIN, voir SecurityConfig). */
@RestController
@RequestMapping("api/users")
public class UserController {

    public record UserView(Long id, String username, String role) { }

    public record NewUser(String username, String password, String role) { }

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping
    public List<UserView> list() {
        return users.findAll().stream()
                .map(u -> new UserView(u.getId(), u.getUsername(), u.getRole().toLowerCase()))
                .toList();
    }

    @PostMapping
    public UserView create(@RequestBody NewUser body) {
        String username = body.username() == null ? "" : body.username().trim();
        if (username.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom d'utilisateur obligatoire");
        }
        if (body.password() == null || body.password().length() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe : 4 caractères minimum");
        }
        String role = body.role() == null ? "" : body.role().toUpperCase();
        if (!role.equals("ADMIN") && !role.equals("USER")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rôle invalide (admin ou user)");
        }
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur existe déjà");
        }
        AppUser saved = users.save(new AppUser(username, encoder.encode(body.password()), role));
        return new UserView(saved.getId(), saved.getUsername(), saved.getRole().toLowerCase());
    }

    @DeleteMapping("{id}")
    public void delete(@PathVariable Long id, Authentication auth) {
        AppUser target = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        if (target.getUsername().equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous ne pouvez pas supprimer votre propre compte");
        }
        if (target.getRole().equals("ADMIN") && users.countByRole("ADMIN") <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de supprimer le dernier admin");
        }
        users.deleteById(id);
    }
}
