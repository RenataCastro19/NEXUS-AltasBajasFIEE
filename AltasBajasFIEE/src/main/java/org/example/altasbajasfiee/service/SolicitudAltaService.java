package org.example.altasbajasfiee.service;

import org.example.altasbajasfiee.dto.SituacionInscripcionDTO;
import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.*;
import org.example.altasbajasfiee.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.altasbajasfiee.dto.SituacionInscripcionDTO;
import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SolicitudAltaService {

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private BloqueService bloqueService;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private SolicitudDetalleRepository solicitudDetalleRepository;

    @Autowired
    private SolicitudTramiteRepository solicitudTramiteRepository;

    @Autowired
    private PeriodoService periodoService;

    @Autowired
    private HorarioService horarioService;

    /*metodo que procesa la solicitud de ALTA de un alumno, Revisa las reglas en orden y si todas pasan
        guarda la solicitud como PENDIENTE. si una falla, lanza ReglaNegocioException y se deshace todo
    */
    @Transactional
    public SolicitudDetalleDTO solicitarAlta(Integer idAlumno, Integer idGrupo) {

        //la hora la da el servidor
        LocalDateTime momento = periodoService.ahora();

        //buscamso el alumno
        //orElseThrow() significa que si no hay alumno obtenido, lanza esta Excepcion, dentro va una expresion lambda
        Alumno alumno = alumnoRepository.findById(idAlumno).orElseThrow(() -> new ReglaNegocioException("El alumno no existe"));
        //obtenemos grupo
        Grupo grupo = grupoRepository.findById(idGrupo).orElseThrow(() -> new ReglaNegocioException("El grupo no existe"));


        Periodo periodo = periodoService.periodoActivo();
        Integer idPeriodo = periodo.getIdPeriodo();

        //el grupo debe ser del periodo activo

        if(!grupo.getPeriodo().getIdPeriodo().equals(idPeriodo)){
            throw new ReglaNegocioException("Ese grupo no es del periodo actual.");
        }

        //el alumno debe tener su horario confirmado
        if(!horarioService.yaConfirmo(idAlumno, idPeriodo)){
            throw new ReglaNegocioException("Primero confirma tu horario actual.");
        }

        //el grupo debe ofrecese a su carrera
        if(!grupoRepository.seOfreceACarrera(grupo.getIdGrupo(), alumno.getProgramaEducativo().getIdProgramaEducativo())){
            throw new ReglaNegocioException("Ese grupo no se ofrece a tu carrera.");

        }


        //la ventana de inscripcion del alumno debe de estar abierta
        //se reusa bloqueServive, pq este ya calcula el bloqeu del alumno y si hoy esta disponible la ventanan
        SituacionInscripcionDTO situacion = bloqueService.obtenerSituacion(idAlumno, idPeriodo, momento);

        if (!situacion.isVentanaAbierta()) {
            throw new ReglaNegocioException("Tu ventana de inscripción es del " + situacion.getFechaInicio() + " al " + situacion.getFechaFin());
        }

        //REGLA: EL ALUMNO YA TIENE ESTA MATERIA APROBADA O CURSANDO?
        Integer idEE = grupo.getExperienciaEducativa().getIdEE();

        //estado de la inscripcion que impide volver a pedir la materia
        List<EstadoInscripcion> estadosQueBloquean = List.of(EstadoInscripcion.APROBADA, EstadoInscripcion.CURSANDO);

        //REGLA: YA HAY UNA SOLCITUD PENDIENTE DE ESTE ALUMNO PARA ESTE GRUPO?
        boolean yaTieneMateria = inscripcionRepository.tieneMateria(idAlumno, idEE, estadosQueBloquean);

        if (yaTieneMateria) {
            throw new ReglaNegocioException("La materia " + grupo.getExperienciaEducativa().getNombreEE() + " está siendo cursada o ya fue aprobada.");
        }

        boolean yaPidioGrupo = solicitudDetalleRepository.existsBySolicitudTramiteAlumnoIdAlumnoAndGrupoIdGrupoAndEstado(idAlumno, idGrupo, EstadoSolicitudDetalle.PENDIENTE);

        if(yaPidioGrupo) {
            throw new ReglaNegocioException("Ya tienes una solicitud pendiente para ese grupo");
        }

        //no debe de chocar con su horario ni pasar de 95 creditos
        horarioService.revisarChoqueYCreditos(alumno, grupo, periodo);


        //hay cupo en el grupo?
        //cuantas incripicones del grupo estan en estado CURSANDO
        long ocupados= inscripcionRepository.countByGrupoIdGrupoAndEstado(idGrupo,EstadoInscripcion.CURSANDO);

        //Se obtiene el numero de cupo maximo del grupo y se resta con los ocupados(CURSANDO)
        //y si ese resultado es < o = que cero, ya no hay lugar libre en el grpo
        if(grupo.getCupoMax() - ocupados <=0){
            throw new ReglaNegocioException("El grupo ya no tiene lugares disponibles");
        }

        //BUSCAR O CREAR EL TRAMITE
        LocalDate fecha = momento.toLocalDate();
        //se busca alumno y periodo
        SolicitudTramite tramite = solicitudTramiteRepository
                .findByAlumnoIdAlumnoAndPeriodoIdPeriodo(idAlumno, idPeriodo)
                //si tramite trae la informacion, se usa, si esta vacio, se ejecua la lambda para crear uno neuvo
                .orElseGet(() -> {
                    //crea un nuevo tramite vacio en memoria
                    SolicitudTramite nuevo = new SolicitudTramite();
                    //le asigna el alumno dueño de la carpeta de su tramite
                    nuevo.setAlumno(alumno);
                    //se le asigna el perido,tomado delg grupo que se pidio
                    nuevo.setPeriodo(periodo);
                    //se le pone fecha a la solicitud
                    nuevo.setFechaSolicitud(fecha);
                    //devuelve el objeto ya guardado, el id se genera en postgrest, es resultado de la lambda
                    return solicitudTramiteRepository.save(nuevo);
                });

        //CREAR LA SOLICITUD
        //se crea la solicitud concreta, o sea el tramite de querer cierto grupo
        //se crea vacia y se va llenando
        SolicitudDetalle detalle= new SolicitudDetalle();
        //se conecta al alumno con su detalle de tramite creado
        detalle.setSolicitudTramite(tramite);
        //se conecta con el grupo que alumno pidioo
        detalle.setGrupo(grupo);
        //se asigna tipo de alta pq queire entrar a la materia
        detalle.setTipoSolicitud(TipoSolicitud.ALTA);
        detalle.setEstado(EstadoSolicitudDetalle.PENDIENTE);

        //guarda el detalle ne la bd y devuelve el objeto ya guardado con su id generado
        SolicitudDetalle guardado = solicitudDetalleRepository.save(detalle);

        //convierte al entidad "guardado" en un dto y lo devuelve
        return new SolicitudDetalleDTO(guardado);
    }

    //devuelve las solicitudes de un alumno, las mas recientes primero, ya convertidad a DTO
    @Transactional(readOnly = true)
    public List<SolicitudDetalleDTO> misSolicitudes(Integer idAlumno){
        List<SolicitudDetalle> detalles = solicitudDetalleRepository.findBySolicitudTramiteAlumnoIdAlumnoOrderByIdSolicitudDetalleDesc(idAlumno);

        List<SolicitudDetalleDTO> resultado = new ArrayList<>();
        for (SolicitudDetalle d : detalles) {
            resultado.add(new SolicitudDetalleDTO(d));

        }
        return resultado;

    }


}
