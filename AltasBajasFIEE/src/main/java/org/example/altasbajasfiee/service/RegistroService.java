package org.example.altasbajasfiee.service;


import org.example.altasbajasfiee.dto.RegistroDTO;
import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.CodigoVerificacion;
import org.example.altasbajasfiee.model.ProgramaEducativo;
import org.example.altasbajasfiee.model.Proposito;
import org.example.altasbajasfiee.repository.AlumnoRepository;
import org.example.altasbajasfiee.repository.CodigoVerificacionRepository;
import org.example.altasbajasfiee.repository.ProgramaEducativoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.example.altasbajasfiee.dto.CodigoDTO;
import org.example.altasbajasfiee.model.Alumno;

@Service
public class RegistroService {

    private static final int MINUTOS_VIGENCIA=15;
    private static final int MAX_INTENTOS = 5;
    private static final String DOMINIO = "@estudiantes.uv.mx";
    private static final int SEGUNDOS_REENVIO = 60;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private ProgramaEducativoRepository programaEducativoRepository;

    @Autowired
    private CodigoVerificacionRepository codigoVerificacionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CorreoService correoService;

    //generador de numero aleatorios,
    private final SecureRandom aleatorio = new SecureRandom();


    //metodo registrar para cuando el alumno ya llenó el formulario y devuelve el correo que al que se envia el codigo
    /*recordar que el Transactional es el que hace que la accion a la bd se
     haga siempre y cuando cumpla sin errores, si sucede algo no se hace
     la accion a la bd
     Esto se manda a la tabla temporal, aun no se crea el alumno
     */
    @Transactional
    public String registrar(RegistroDTO datos) {

        //se limpia la matricula de Z con su metodo
        String matricula = limpiarMatricula(datos.getMatricula());

        //revisar que cumpla con el formato
        if (!matricula.matches("S\\d{8}")){
            throw new ReglaNegocioException("La matrícula debe tener formato S seguido de 8 dígitos, por ejemplo S22000001");
        }

        // revisar si la matricula ya esta registrada
        if(alumnoRepository.findByMatriculaAlumno(matricula).isPresent()){
            throw new ReglaNegocioException("Esa matrícula ya tiene una cuenta. Inicia sesión o recupera tu contraseña.");
        }

        //revisar que tenga nombre completo
        if(datos.getNombre()== null || datos.getNombre().isBlank()){
            throw new ReglaNegocioException("Escribe tu nombre completo");
        }

        //si no mandaron carrera, se rechaza antes de buscar
        if(datos.getIdProgramaEducativo()==null){
            throw new ReglaNegocioException("Elige tu carrera");
        }

        //si si mandaraon carrera, se busca y si no existe lanza la excepcion
        ProgramaEducativo programa = programaEducativoRepository.findById(datos.getIdProgramaEducativo()).orElseThrow(() -> new ReglaNegocioException("Elige tu carrera"));

        //revisar que la contraseña sea del tamaño adecuado
        if(datos.getContrasena()==null || datos.getContrasena().length()<8 || datos.getContrasena().length()>72){
            throw new ReglaNegocioException("La contraseña debe tener entre 8 y 72 caracteres");
        }

        //borra el codigo anterior de la matricula y genera uno nuevo
        codigoVerificacionRepository.deleteByMatriculaAndProposito(matricula, Proposito.REGISTRO);
        String codigo = generarCodigo();

        CodigoVerificacion registro= new CodigoVerificacion();
        registro.setMatricula(matricula);
        registro.setProposito(Proposito.REGISTRO);
        registro.setCodigoHash(passwordEncoder.encode(codigo));
        registro.setNombreAlumno(datos.getNombre().trim());
        registro.setProgramaEducativo(programa);
        registro.setContrasenaHash(passwordEncoder.encode(datos.getContrasena()));
        registro.setFechaCreacion(LocalDateTime.now());
        registro.setFechaExpira(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        registro.setIntentos(0);
        codigoVerificacionRepository.save(registro);

        //arma el correo, se envia codigo y se devuelve el correo
        String correo ="z" + matricula + DOMINIO;
        correoService.enviarCodigo(correo, codigo, Proposito.REGISTRO);
        return correo;
    }

    //metodo para confirmar que el alumno escribio el codigo que le llego
    // si es correcto se crea el Alumno con los datos que que esperaban
    //en el noRollback es para que en el caso de que falle un intento al meter el codigo, no se borre los intentos ni la info
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public void confirmar(CodigoDTO datos) {

        //limpia la matricula y el codigo
        String matricula = limpiarMatricula(datos.getMatricula());
        String codigo = datos.getCodigo() == null ? "" : datos.getCodigo().trim();


        //buscar el codigo pendiente, si no hya se rechaza
        CodigoVerificacion registro = codigoVerificacionRepository
                .findByMatriculaAndProposito(matricula, Proposito.REGISTRO)
                .orElseThrow(() -> new ReglaNegocioException("No hay un registro pendiente para esa matrícula. Vuelve a registrarte."));

        //codigo vencido, si la hora actual es despues de la hora de expiracion
        if (LocalDateTime.now().isAfter(registro.getFechaExpira())) {
            throw new ReglaNegocioException("El código ya venció. Pide uno nuevo.");
        }

        //intentos agotados
        if (registro.getIntentos() >= MAX_INTENTOS) {
            throw new ReglaNegocioException("Escribiste mal el código demasiadas veces. Pide uno nuevo.");
        }

        //compara el codigo
        if (!passwordEncoder.matches(codigo, registro.getCodigoHash())) {
            registro.setIntentos(registro.getIntentos() + 1);
            codigoVerificacionRepository.save(registro);
            throw new ReglaNegocioException("El código no es correcto.");
        }

        //por si la matricula se registro, por ejemplo en otra pestaña
        if (alumnoRepository.findByMatriculaAlumno(matricula).isPresent()) {
            throw new ReglaNegocioException("Esa matrícula ya tiene una cuenta. Inicia sesión.");
        }

        //crea al alumno
        Alumno alumno= new Alumno();
        alumno.setMatriculaAlumno(matricula);
        alumno.setNombreAlumno(registro.getNombreAlumno());
        alumno.setCorreoInstitucional("z" + matricula + DOMINIO);
        alumno.setProgramaEducativo(registro.getProgramaEducativo());
        alumno.setContrasena(registro.getContrasenaHash());
        alumnoRepository.save(alumno);
        //el codigo ya se uso , se borra para que no se pueda usar otra vez
        codigoVerificacionRepository.delete(registro);
    }


    @Transactional
    public String reenviar(CodigoDTO datos){
        //se limpia la matricula
        String matricula = limpiarMatricula(datos.getMatricula());

        //buscar registro pendiente, si no hay se debe rechazar
        CodigoVerificacion registro= codigoVerificacionRepository
                .findByMatriculaAndProposito(matricula, Proposito.REGISTRO)
                .orElseThrow(() -> new ReglaNegocioException("No hay un registro pendiente para esa matrícula. Vuelve a registrarte."));

        //esperar 60 seg entre envios de codigos
        if(LocalDateTime.now().isBefore(registro.getFechaCreacion().plusSeconds(SEGUNDOS_REENVIO))){
            throw new ReglaNegocioException("Espera un minuto antes de pedir otro código.");
        }

        //codigo nuevo
        String codigo = generarCodigo();

        //se actualiza el registro con el codgio nuevo
        registro.setCodigoHash(passwordEncoder.encode(codigo));
        registro.setFechaCreacion(LocalDateTime.now());
        registro.setFechaExpira(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        registro.setIntentos(0);
        codigoVerificacionRepository.save(registro);

        //enviar el codigo nuevo y devolver el correo
        String correo = "z" + matricula + DOMINIO;
        correoService.enviarCodigo(correo, codigo, Proposito.REGISTRO);
        return correo;

    }













    //metodo para limpiar la matricula
    private String limpiarMatricula(String texto) {
        if(texto == null){
            return "";
        }

        String matricula = texto.trim().toUpperCase();
        //se le quita la z
        if(matricula.startsWith("ZS")){
            matricula= matricula.substring(1);
        }
        return matricula;
    }

    //genera el codigo de 6 digitos
    private String generarCodigo(){
        return String.format("%06d", aleatorio.nextInt(1_000_000));
    }





}
