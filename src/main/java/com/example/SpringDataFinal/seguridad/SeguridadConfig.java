package com.example.SpringDataFinal.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Inicio de sesión con Facebook (OAuth2).
 * La contraseña NUNCA pasa por nuestra aplicación: el usuario la escribe en la página
 * oficial de Facebook, y Facebook nos devuelve quién es (su id y su nombre).
 */
@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain filtroDeSeguridad(HttpSecurity http) throws Exception {
        http
            // Qué se puede ver sin iniciar sesión: solo la página de login, los estilos y los errores.
            // Todo lo demás (la página de tareas y la API) pide haber iniciado sesión.
            .authorizeHttpRequests(permisos -> permisos
                .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
                .anyRequest().authenticated())

            // Login con Facebook: nuestra página /login tiene el botón "Continuar con Facebook"
            .oauth2Login(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/", true))

            // Cerrar sesión: vuelve a la página de login con un aviso
            .logout(salir -> salir
                .logoutSuccessUrl("/login?salio"))

            // El JS (tareas.js) llama a la API con fetch; la API no usa token CSRF
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }

}
