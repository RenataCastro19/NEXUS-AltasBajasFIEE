package org.example.altasbajasfiee.seguridad;

/*
* este se ejecuta una vez por peticion antes de los controladores,
* si la peticion trae la autorizacion y el token es valido, dice quien es el usuario y que rol tiene
* */

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

//extends OncePerRequestFilter: hereda el funcionamiento de filtro; nosotros solo escribimos doFilterInternal
public class FiltroJwt extends OncePerRequestFilter {

    //es el servicio que lee y valida los tokens
    private final JwtServicio jwtServicio;
    //el constructor seguridadConfig que lo llama con new FiltroJwt
    public FiltroJwt(JwtServicio jwtServicio) {
        this.jwtServicio = jwtServicio;
    }


    //peticion: lo que mandó React; respuesta: lo que se devolverá; cadena: el siguiente paso
    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {

        //lee el encabezado, si reacr no lo mando , queda null
        String encabezado = peticion.getHeader("Authorization");
        // solo se revisa si existe y empieza con Bearer
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            //quita los 7 caracteres de "Bearer " y deja solo el token
            String token = encabezado.substring(7);

            try {
                //valida el token y obtiene sus datos; si la firma no coincide o ya vencio,salta al catch
                UsuarioSesion usuario = jwtServicio.leerToken(token);
                //convierte el tipo en un permiso de spring security o sea ALUMNO pasa a ROLE_ALUMNO
                SimpleGrantedAuthority permiso= new SimpleGrantedAuthority("ROLE_" + usuario.tipo());

                /*crea el obj de autenticacion con sus tres datos:
                * usuario, es el que recibe el controlador con su @AutheticationPrincipal
                * null: la contraseña, ya no se necesita pq el token ya fue validado
                * List.of , la lista de permisos del usuario
                * cuando ya se usa este constructor de tres datos, lo marca como autenticado
                * */
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(usuario, null, List.of(permiso));

                //ya aqui se guarda la autenticacion en el contexto de seguridad de esta peticion
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            }catch (JwtException | IllegalArgumentException e) {
                //token con firma invalida, modificado o vencido o tiene id que no es un numero, se limpia contexto
                SecurityContextHolder.clearContext();
            }

        }
        //siempre pasa la peticion al sigueitne filtro de la cadena, si la ruta exige sesion y no hubo token valido respondera 401
        cadena.doFilter(peticion, respuesta);

    }


}
