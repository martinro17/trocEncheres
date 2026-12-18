package fr.eni.trocencheres.configuration.security;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class TrocEncheresSecurityConfig {
    @Bean
    UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);
        jdbcUserDetailsManager.setUsersByUsernameQuery("""
                SELECT email, mot_de_passe, actif
                FROM UTILISATEURS
                WHERE email = ?
                """);
        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery("""
                SELECT u.email, r.role
                FROM UTILISATEURS u
                JOIN ROLES r ON u.administrateur = r.is_admin
                WHERE u.email = ?
                """);
        return jdbcUserDetailsManager;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        HttpMethod.GET,
                        "/",
                        "/inscription",
                        "/encheres",
                        "/encheres/*",
                        "/css/**",
                        "/images/**",
                        "/js/**",
                        "/uploads/**",
                        "/favicon.ico",
                        "/login",
                        "/error")
                .permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/inscription")
                .permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/vendre",
                        "/vendre/*/photo",
                        "/vendre/*/annuler-vente",
                        "/vendre/*/modifier-vente",
                        "/profil",
                        "/profil/*",
                        "/profil/modifier",
                        "/profil/credits")
                .hasAnyRole("USER", "ADMIN")

                .requestMatchers(
                        HttpMethod.POST,
                        "/vendre",
                        "/vendre/*/photo",
                        "/vendre/*/annuler-vente",
                        "/vendre/*/modifier-vente",
                        "/profil/modifier",
                        "/encheres/*",
                        "/encheres/*/livrer",
                        "/profil/credits")
                .hasAnyRole("USER", "ADMIN")

                .requestMatchers(
                        "/profil/modifier-mdp")
                .hasRole("USER")

                .requestMatchers(
                        "/admin",
                        "/admin/**")
                .hasRole("ADMIN")

                .anyRequest().denyAll());

        // Login configuration
        http.formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .defaultSuccessUrl("/", true));

        // Logout configuration
        http.logout(logout -> logout
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutRequestMatcher(
                        PathPatternRequestMatcher.withDefaults()
                                .matcher("/logout"))
                .logoutSuccessUrl("/")
                .permitAll());

        // limit user to one active session
        http.sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .expiredUrl("/login?expired"));

        return http.build();
    }

    // limit user to one active session
    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
