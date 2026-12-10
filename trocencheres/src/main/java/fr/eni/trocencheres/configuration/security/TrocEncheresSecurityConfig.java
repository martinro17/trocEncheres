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

@Configuration
@EnableWebSecurity
public class TrocEncheresSecurityConfig {
    @Bean
    UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);
        jdbcUserDetailsManager.setUsersByUsernameQuery("""
                SELECT email, mot_de_passe, 1 FROM UTILISATEURS
                WHERE email = ?
                """);
        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery("""
                SELECT u.pseudo, r.role
                     FROM UTILISATEURS u
                     JOIN ROLES r ON u.administrateur = r.is_admin
                     WHERE u.email = ?
                 """);
        return jdbcUserDetailsManager;
    }

    // TODO: update paths, form POST only USERS (ADMIN?)
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(HttpMethod.GET,
                    "/",
                    "/inscription",
                    "/encheres",
                    "/css/**",
                    "/images/**",
                    "/js/**",
                    "/favicon.ico").permitAll()
                    .requestMatchers(HttpMethod.GET,
                            "/vendre",
                            "/profil",
                            "/profil/modifier")
                    .hasAnyRole("USER", "ADMIN");
            // .requestMatchers(HttpMethod.GET, "", "").hasAnyRole("USER", "ADMIN");
            // .requestMatchers(HttpMethod.POST, "", "").hasAnyRole("USER", "ADMIN");
            auth.anyRequest().denyAll();
        });

        // login form to use
        http.formLogin(form -> {
            form.loginPage("/login").permitAll();
            form.defaultSuccessUrl("/", true);
        });

        // Actions on logout and form to use (default)
        http.logout(logout -> {
            logout.invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .deleteCookies("JSESSIONID")
                    .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/logout"))
                    .logoutSuccessUrl("/")
                    .permitAll();
        });

        return http.build();
    }
}
