package co.edu.asisu.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import co.edu.asisu.service.AutenticacionServicio;

@Configuration
public class SeguridadWebConfig {

    @Bean
    UserDetailsService userDetailsService(AutenticacionServicio autenticacion) {
        return autenticacion::cargarDetalles;
    }

    @Bean
    AuthenticationSuccessHandler inicioPorRol() {
        return (request, response, authentication) -> {
            String destino = authentication.getAuthorities().stream()
                    .map(Object::toString)
                    .filter(rol -> rol.equals("ROLE_ADMINISTRADOR")
                            || rol.equals("ROLE_DOCENTE") || rol.equals("ROLE_ESTUDIANTE"))
                    .findFirst()
                    .map(rol -> switch (rol) {
                        case "ROLE_ADMINISTRADOR" -> "/panel/administrador";
                        case "ROLE_DOCENTE" -> "/panel/docente";
                        default -> "/panel/estudiante";
                    }).orElse("/login?error");
            response.sendRedirect(request.getContextPath() + destino);
        };
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, AuthenticationSuccessHandler inicioPorRol)
            throws Exception {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/", "/login", "/css/**", "/js/**", "/acceso-denegado", "/error").permitAll()
                .requestMatchers("/admin/**", "/panel/administrador").hasRole("ADMINISTRADOR")
                .requestMatchers("/docente/**", "/panel/docente").hasRole("DOCENTE")
                .requestMatchers("/estudiante/**", "/panel/estudiante").hasRole("ESTUDIANTE")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("codigo")
                .passwordParameter("contrasena")
                .successHandler(inicioPorRol)
                .failureUrl("/login?error"))
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID"))
            .sessionManagement(sesion -> sesion.sessionFixation(fix -> fix.changeSessionId()))
            .exceptionHandling(excepciones -> excepciones.accessDeniedPage("/acceso-denegado"));
        // CSRF permanece habilitado; Thymeleaf inyecta el token en formularios POST con th:action.
        return http.build();
    }
}
