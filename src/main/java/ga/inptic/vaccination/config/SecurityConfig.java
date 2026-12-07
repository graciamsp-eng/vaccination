package ga.inptic.vaccination.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Sécurité : authentification par formulaire, mots de passe BCrypt, 3 rôles (exigence S1). */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/error", "/error/**", "/css/**").permitAll()
                .requestMatchers("/espace-parent/**").hasRole("PARENT")
                .requestMatchers("/stocks/**", "/vaccins/**", "/calendrier/**", "/centres/**",
                        "/statistiques/**", "/journal/**").hasRole("RESPONSABLE_CENTRE")
                .requestMatchers("/enfants/**", "/parents/**", "/doses/**", "/retards/**", "/carnet/**")
                        .hasAnyRole("AGENT_SANTE", "RESPONSABLE_CENTRE")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
