package ma.zaari.med.rag.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ma.zaari.med.rag.entities.AppUser;
import ma.zaari.med.rag.repositories.UserRepository;

/** Crée les deux comptes de départ quand la table est vide (admin et étudiant). */
@Component
public class UserSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminName, adminPassword, userName, userPassword;

    public UserSeeder(UserRepository users, PasswordEncoder encoder,
            @Value("${app.security.admin-username}") String adminName,
            @Value("${app.security.admin-password}") String adminPassword,
            @Value("${app.security.user-username}") String userName,
            @Value("${app.security.user-password}") String userPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminName = adminName;
        this.adminPassword = adminPassword;
        this.userName = userName;
        this.userPassword = userPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        users.save(new AppUser(adminName, encoder.encode(adminPassword), "ADMIN"));
        users.save(new AppUser(userName, encoder.encode(userPassword), "USER"));
    }
}
