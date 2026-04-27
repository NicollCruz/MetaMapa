package ar.utn.ba.ddsi.autenticacion.config;

import ar.utn.ba.ddsi.autenticacion.filters.JwtAutenticadorFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println("Iniciando security filter chain");

        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Servidor Stateless, no maneja sesiones
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers("/api/auth/**").permitAll(); // Rutas públicas
                auth.requestMatchers("/api/auth/user/roles-permisos").authenticated();
                auth.anyRequest().authenticated();
            })
            .addFilterBefore(new JwtAutenticadorFilter(), UsernamePasswordAuthenticationFilter.class); // JwtAuthenticationFilter -> middleware (todas las request pasan por esta clase filtro)

        return http.build();
    }
}
