package ma.zaari.med.rag.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Sécurité minimale : HTTP Basic sans session, deux rôles.
 *  - ADMIN : ajoute / supprime le contexte (POST et DELETE /api/ingest)
 *  - USER  : recherche (RAG), liste et télécharge les rapports
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/ingest").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/ingest").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll())
            .httpBasic(b -> b.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder encoder,
            @Value("${app.security.admin-username}") String adminName,
            @Value("${app.security.admin-password}") String adminPassword,
            @Value("${app.security.user-username}") String userName,
            @Value("${app.security.user-password}") String userPassword) {
        return new InMemoryUserDetailsManager(
                User.withUsername(adminName).password(encoder.encode(adminPassword)).roles("ADMIN", "USER").build(),
                User.withUsername(userName).password(encoder.encode(userPassword)).roles("USER").build());
    }
}
