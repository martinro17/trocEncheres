package fr.eni.trocencheres.configuration.security;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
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
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager();
        jdbcUserDetailsManager.setUsersByUsernameQuery("""
            SELECT pseudo, mot_de_passe, 1 FROM UTLISATEURS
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

    @Bean
    SecurityFilterChain filterCahin(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(HttpMethod.GET, "/", "/css/**", "/images/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/vendre", "/profil").hasAnyRole("USER", "ADMIN");
                //.requestMatchers(HttpMethod.GET, "", "").hasAnyRole("USER", "ADMIN");
                ;
            auth.anyRequest().denyAll();
        });

        // login form to use 
        http.formLogin(form -> {
            form.loginPage("/login").permitAll();
            form.defaultSuccessUrl("/");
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