package org.example.altasbajasfiee.service;

import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;
import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.*;
import org.example.altasbajasfiee.repository.InscripcionRepository;
import org.example.altasbajasfiee.repository.SolicitudDetalleRepository;
import org.example.altasbajasfiee.repository.UsuarioRepository;
import org.example.altasbajasfiee.repository.UsuarioRolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SecretarioService {


    @Autowired
    private SolicitudDetalleRepository solicitudDetalleRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolRepository usuarioRolRepository;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private PeriodoService periodoService;

    //LISTAR SOLCITUDES PENDIENTES
    @Transactional(readOnly = true)
    public List<SolicitudDetalleDTO> listarPendientes(){

        //se pide al repository todas las solciitudes cuyo estado sea pendiente, se ordenan por id de las mas antiguas a las mas nuevas
        List<SolicitudDetalle> pendientes= solicitudDetalleRepository.findByEstadoOrderByIdSolicitudDetalleAsc(EstadoSolicitudDetalle.PENDIENTE);

        //lista vacia dodne va a ir guardando las fichas planas
        List<SolicitudDetalleDTO> resultado = new ArrayList<>();

        //recorre cada solicitud pendiente
        for(SolicitudDetalle d : pendientes){
            //convierte al entidad en dto, pq el construc del dto copia solo los dsatos que el front necesita y se agrega a la lsita resultado
            resultado.add(new SolicitudDetalleDTO(d));
        }
        //lista compelta en arreglo json
        return resultado;
    }

    //ACEPTAR UNA SOLICITUD
    @Transactional
    public SolicitudDetalleDTO aceptar(Integer idSolicitudDetalle, Integer idSecretario){

        //quien resuelve la soli, debe ser secretario
        Usuario secretario = validarSecretario(idSecretario);
        //la solicitud debe existir y seguir pendiente
        SolicitudDetalle  detalle = buscarPendiente(idSolicitudDetalle);

        //se saca de la soli  el grupo que el alumno pidio
        Grupo grupo = detalle.getGrupo();
        Alumno alumno= detalle.getSolicitudTramite().getAlumno();

        //revisa de nuevo el cupo
        long ocupados = inscripcionRepository.countByGrupoIdGrupoAndEstado(grupo.getIdGrupo(), EstadoInscripcion.CURSANDO);

        if(grupo.getCupoMax() - ocupados <= 0){
            throw new ReglaNegocioException("El grupo ya no tiene lugares disponibles");
        }

        horarioService.revisarChoqueYCreditos(alumno, grupo, periodoService.periodoActivo());

        //hay cupo se crea vacia la inscripcio del alumno
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setAlumno(alumno);
        inscripcion.setGrupo(grupo);
        inscripcion.setEstado(EstadoInscripcion.CURSANDO);
        inscripcionRepository.save(inscripcion);//guarda la inscripcion a la base de datos

        //se marca la solicitud como resulta
        detalle.setEstado(EstadoSolicitudDetalle.ACEPTADA);
        detalle.setSecretario(secretario);
        //fecha de solucion con la hora del sistema
        detalle.setFechaSolucion(periodoService.ahora().toLocalDate());

        SolicitudDetalle guardado = solicitudDetalleRepository.save(detalle);

        return new SolicitudDetalleDTO(guardado);
    }

    //RECHAZAR SOLICITUD
    @Transactional
    public SolicitudDetalleDTO rechazar(Integer idSolicitudDetalle, Integer idSecretario){
        Usuario secretario = validarSecretario(idSecretario);
        SolicitudDetalle detalle = buscarPendiente(idSolicitudDetalle);

        // aqui no se revisa cupo ni se crea inscripcio
        //cambia el estado a rechazada, guarda quien lo resolcio y cuando
        detalle.setEstado(EstadoSolicitudDetalle.RECHAZADA);
        detalle.setSecretario(secretario);
        detalle.setFechaSolucion(periodoService.ahora().toLocalDate());

        //guarda y devuvle la fecha ya actualizada
        return new SolicitudDetalleDTO(solicitudDetalleRepository.save(detalle));

    }

    //COMPRUBA QUE EL USUARIO EXISTA Y TENGA EL ROL SECRETARIO
    private Usuario validarSecretario(Integer idSecretario){
        Usuario usuario = usuarioRepository.findById(idSecretario).orElseThrow(() ->  new ReglaNegocioException("El usuario no existe"));

        boolean esSecretario = usuarioRolRepository.existsByUsuarioIdUsuarioAndRolNombreRol(idSecretario, "SECRETARIO");

        if(!esSecretario){
            throw new ReglaNegocioException("Solo un secretatio puede resolver la solicitud");
        }

        return usuario;
    }

    //BUSCA LA SOLICITUD POR ID Y COMPRUEBA QUE SIGA PENDEINTE
    private SolicitudDetalle buscarPendiente(Integer idSolicitudDetalle){

        //busca la solic y si no existe lanza excepcion
        SolicitudDetalle detalle = solicitudDetalleRepository.findById(idSolicitudDetalle)
                .orElseThrow(() -> new ReglaNegocioException("El solicitud no existe"));

        //si su estado no es pendiente no puede ya ser revisada
        if(detalle.getEstado() != EstadoSolicitudDetalle.PENDIENTE){
            throw new ReglaNegocioException("Esa solicitu ya fue resuelta.");
        }
        return detalle;
    }
}
