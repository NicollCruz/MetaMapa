package ar.utn.ba.ddsi.clienteLiviano.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import ar.utn.ba.ddsi.clienteLiviano.providers.CustomAuthProvider;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    // Este metodo es para decirle a SpingSecurity que la clase CustomAuthProvider se encarga de la autenticación
    @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
            .authenticationProvider(provider)
            .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/perfil" ).authenticated()
                .requestMatchers("/admin","/admin/moderacion","/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/panel-contribuyente", "/hechos/{id}/modificar").hasRole("CONTRIBUYENTE")
                .anyRequest().permitAll() // En principio, primero liberamos todas las rutas
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .defaultSuccessUrl("/", true)
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) ->
                    response.sendRedirect("/login?unauthorized") // Usuario no autenticado
                )
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    response.sendRedirect("/") // Usuario sin permisos
                )
            );

        return http.build();
    }
}
