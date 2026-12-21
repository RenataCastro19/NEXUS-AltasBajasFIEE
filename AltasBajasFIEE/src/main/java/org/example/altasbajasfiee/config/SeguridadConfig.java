package org.example.altasbajasfiee.config;

/*
* Crea el PasswordEncoder (BCrypt) que pide AuthService.
* Define las reglas por ruta: cuáles son públicas, cuáles exigen el rol ALUMNO y cuáles el rol SECRETARIO.
* Coloca FiltroJwt en la cadena, antes del filtro de autenticación estándar de Spring, para que el usuario ya esté registrado cuando se revisen las reglas.
* Configura CORS dentro de Spring Security. Por eso CorsConfig se borra.
* Responde 401 cuando no hay sesión. Por defecto Spring respondería 403, y el cliente.js solo reacciona al 401.
* */

import org.example.altasbajasfiee.seguridad.FiltroJwt;
import org.example.altasbajasfiee.seguridad.JwtServicio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.springframework.security.authorization.SingleResultAuthorizationManager.permitAll;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {


    //lista de origenes, direcciones del front que pueden llamar al back, se lee del aplication.properties
    @Value("${nexus.cors.origenes}")
    private List<String> origenes;

    //@Bean - hace que el obj que deveulve este metod lo guarda Spring y lo inyecta donde se pida
    //este es para hacer el passwordEncoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //este bean es el que hace la caena de filtros de seguridad, con el HttpSecurity que configura la seguridad paso a paso.
    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http, JwtServicio jwtServicio) throws Exception {
        http
                //csrf desactivado, pq no usamos cookies
                .csrf(csrf -> csrf.disable())
                //cors usa la config del metodo de origenesPermitidos
                .cors(cors -> cors.configurationSource(origenesPermitidos()))
                //el servidor no guarda sesion, cada peticion se identifica por su tokenn
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                //se desactiva la pantalla de loggin y la ventana de usuario que spring trae por defecto
                .formLogin(formulario -> formulario.disable())
                .httpBasic(basico -> basico.disable())

                //reglas por ruta
                .authorizeHttpRequests(reglas -> reglas
                        //options, la consutla previa que hace el navegador antes de un post o put entre cors nunca lelva tokens
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        //login aun no va el token
                        .requestMatchers("/api/auth/**").permitAll()
                        //ruta interna de spring para repsonder los errores, se se bloqeua los errores se convierten en 401
                        .requestMatchers("/error").permitAll()
                        //rutas del alumno, solo con permiso de ROLE_ALUMNO
                        .requestMatchers("/api/alumnos/**").hasRole("ALUMNO")
                        //rutas del secre, solo con permiso de ROLE_SECRETARIO
                        .requestMatchers("/api/secretaria/**").hasRole("SECRETARIO")
                        //oferta de grupos, la ven los dos roles, pero solo con sesion
                        .requestMatchers("/api/periodos/**").authenticated()
                        //cualquier otra ruta se bloqeua
                        .anyRequest().denyAll()

                )
                //sin sesion exitosa en una ruta protegida , responde con 401
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                //coloca FiltroJwt antes del filtro de autenticacion estandar de spring,
                // para que el usuario ya este registrado cuando se revisen las reglas
                .addFilterBefore(new FiltroJwt(jwtServicio), UsernamePasswordAuthenticationFilter.class);
        //build arma la cadena con todo lo configurado
        return http.build();
    }

    //bean configuracion de cors
    @Bean
    public CorsConfigurationSource origenesPermitidos() {
        CorsConfiguration config= new CorsConfiguration();

        config.setAllowedOriginPatterns(origenes);
        //metodos http aceptados
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        //encabezados que react puede mandar, el token y tipo de contenido
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        //aplica esta configuracion a todas las rutas que empiezan con /api/
        UrlBasedCorsConfigurationSource fuente= new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", config);
        return fuente;
    }





}
