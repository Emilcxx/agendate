package com.cruzlabs.agendate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index", "/api/**", "/login", "/webjars/**", "/css/**", "/js/**", "/cancelar/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/agenda").hasAnyRole("ADMIN", "PROFESIONAL")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/agenda", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            );
        
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        PasswordEncoder encoder = passwordEncoder();
        
        // Admin
        UserDetails admin = User.builder()
            .username("admin")
            .password(encoder.encode("admin123"))
            .roles("ADMIN")
            .build();

        // Profesional: Carolina
        UserDetails carolina = User.builder()
            .username("carolina")
            .password(encoder.encode("manicura123"))
            .roles("PROFESIONAL")
            .build();

        // Profesional: Daniela
        UserDetails daniela = User.builder()
            .username("daniela")
            .password(encoder.encode("pedicura123"))
            .roles("PROFESIONAL")
            .build();

        // Profesional: Jazmin
        UserDetails jazmin = User.builder()
            .username("jazmin")
            .password(encoder.encode("jazmin123"))
            .roles("PROFESIONAL")
            .build();

        return new InMemoryUserDetailsManager(admin, carolina, daniela, jazmin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}