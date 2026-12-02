package kz.iitu.springlab.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            Environment environment
    ) throws Exception {

        http.authorizeHttpRequests(auth -> {

            auth.requestMatchers(
                    "/",
                    "/login",
                    "/css/**"
            ).permitAll();

            // Temporary benchmark access
            if (environment.acceptsProfiles(
                    Profiles.of("perf"))) {

                auth.requestMatchers(
                        HttpMethod.GET,
                        "/api/slow"
                ).permitAll();
            }

            auth.requestMatchers(
                    HttpMethod.POST,
                    "/books/*/delete"
            ).hasRole("ADMIN");

            auth.requestMatchers("/books/**")
                    .authenticated();

            auth.requestMatchers(
                    HttpMethod.GET,
                    "/api/authors/**",
                    "/api/popular-books/**",
                    "/api/slow",
                    "/api/csrf"
            ).authenticated();

            auth.requestMatchers(
                    "/api/authors/**",
                    "/api/audit/**",
                    "/actuator/**"
            ).hasRole("ADMIN");

            auth.anyRequest().denyAll();
        });

        http.httpBasic(Customizer.withDefaults());

        http.formLogin(form ->
                form.permitAll());

        http.logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}