package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
@Profile("dev")
@RequiredArgsConstructor
public class SecurityConfig {


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**",
                                        "/h2-console/**", "/image/**", "/error/**")
                                .permitAll()

                                .requestMatchers("/books", "/books/**", "/profile", "/profile/**").authenticated()
//                                .hasAnyRole("CUSTOMER", "EMPLOYEE", "ADMIN")
                                .requestMatchers("/clients", "/clients/**").hasRole("CUSTOMER")
                                //.hasAnyRole("EMPLOYEE", "ADMIN", "CUSTOMER")
//
                                .requestMatchers("/employees", "/employees/**", "/orders/**","/orders").hasAnyRole("EMPLOYEE", "ADMIN")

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
//                .formLogin(withDefaults())
//                .logout(logout -> logout
//                        .logoutUrl("/logout")
//                        .logoutSuccessUrl("/")
//                        .permitAll()
//                );
                .logout(withDefaults());

        return http.build();

    }

//    @Bean
//    public InMemoryUserDetailsManager inMemoryUsers() {
//        log.debug("IN MEMORY USER ");
//        UserDetails admin = User.withUsername("admin@email.com")
//                .password("{bcrypt}$2a$12$XTN0uUh.qc.SDkNNi54JJu5IXOu/UKQkRmbJF3vLSTJ3JYYcaGBki") // password: admin
//                .roles("ADMIN", "CUSTOMER", "EMPLOYEE")
//                .build();
//
//        UserDetails employee = User.withUsername("epmloyee@email.com")
//                .password("{bcrypt}$2a$12$NbAMzB5ChdRPJl9BlD0F1eJO9kBrWImdM41Y01Aw0DbGHAkAHmixe") // password: 1111
//                .roles("EMPLOYEE")
//                .build();
//
//        UserDetails client = User.withUsername("client2@example.com")
//                .password("{bcrypt}$2a$12$My8jL4vHKxyeHpfnwOQfb.PJo7ImKueHv/3pYx3/Xuf2F.lrQVy2O") // password: securepass
//                .roles("CUSTOMER")
//                .build();
//
//        return new InMemoryUserDetailsManager(admin, employee, client);
//    }


//    @Bean
//    public AuthenticationProvider inMemoryAuthProvider() {
//        log.debug("USER IN MEMORY");
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
//        provider.setUserDetailsService(inMemoryUsers());
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//    }

//    @Bean
//    public AuthenticationProvider authenticationProvider() {
//        log.debug("USER NOT FOUND IN MEMORY, GO TO DB ");
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
//        provider.setUserDetailsService(customUserDetailsService);
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//    }


}

//    @Bean
//    public UserDetailsService userDetailsService() {
//        return customUserDetailsService;
//    }
