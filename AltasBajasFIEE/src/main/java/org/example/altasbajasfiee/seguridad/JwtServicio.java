package org.example.altasbajasfiee.seguridad;

/*
* crea el token al iniciar sesion y lo lee en cada peticion.
* tiene las 3 partes separadas
* -encabezado
* -datos
* -firma
*
*
* HMAC-SHA256: el método con que se firma el token.
* Quien tiene la llave puede crear firmas válidas y comprobarlas; sin ella,
* cualquier cambio al token rompe la firma.
*
* La llave es el secreto. Es el texto de JWT_SECRETO (o la clave de desarrollo),
* y vive solo en el backend. Nunca sale de ahí y siempre es la misma.
* La firma es el resultado de mezclar los datos del token con la llave.
* Va pegada al token, como su tercera parte, y es distinta en cada token, porque cada uno tiene datos distintos.
* */


import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtServicio {

    private final SecretKey llave;

    private final long minutos;

    //@value lee los valores de application.properties
    public JwtServicio(@Value("${nexus.jwt.secreto}") String secreto,
                       @Value("${nexus.jwt.minutos}") long minutos) {
        //convierte el texto secreto en bytes y arma la llave; exige minimo 32 bytes
        this.llave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutos = minutos;
    }

    //crea un token con los datos del usuario que acaba de iniciar sesion
    public String generarToken(UsuarioSesion usuario) {
        Date ahora = new Date();

        Date vence = new Date(ahora.getTime() + minutos * 60_000);
        //arma el token nuevo
        return Jwts.builder().subject(String.valueOf(usuario.id()))
                .claim("tipo", usuario.tipo())
                .claim("nombre", usuario.nombre())
                .issuedAt(ahora)
                .expiration(vence)
                .signWith(llave)
                .compact();
    }

    //se lee un token y devuelve quien es. SI la firma no incide, lo modificaron o ya vencio,
    // lanza una excepcion JwtException que el filtro atrapa
    public UsuarioSesion leerToken(String token) {
        Claims datos = Jwts.parser()
                .verifyWith(llave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        //con los datos arma el UsuarioSesion, lo que el resto del sistema necesita de quien solicita la info
        return new UsuarioSesion(
                Integer.valueOf(datos.getSubject()),
                datos.get("tipo", String.class),
                datos.get("nombre", String.class));

    }



}
