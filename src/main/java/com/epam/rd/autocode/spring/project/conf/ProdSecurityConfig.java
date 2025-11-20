package com.epam.rd.autocode.spring.project.conf;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
@Profile("prod")
@RequiredArgsConstructor
public class ProdSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**",
                                "/h2-console/**", "/image/**", "/error/**")
                        .permitAll()
                        .requestMatchers("/books", "/books/**", "/profile", "/profile/**").authenticated()
                        .requestMatchers("/clients", "/clients/**").hasRole("CUSTOMER")
                        .requestMatchers("/employees", "/employees/**", "/orders/**", "/orders").hasAnyRole("EMPLOYEE", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> {
                    log.debug("Configuring form login");
                    form.loginPage("/login")
                            .loginProcessingUrl("/login")
                            .defaultSuccessUrl("/books", true)
                            .failureUrl("/login?error=true")
                            .permitAll();
                })
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .defaultSuccessUrl("/books", true))
                .logout(withDefaults());

        return http.build();

    }

}
