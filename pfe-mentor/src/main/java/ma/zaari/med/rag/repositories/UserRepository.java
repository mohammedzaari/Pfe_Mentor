package ma.zaari.med.rag.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ma.zaari.med.rag.entities.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    long countByRole(String role);
}
