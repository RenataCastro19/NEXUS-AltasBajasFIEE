package org.example.altasbajasfiee.service;


import org.example.altasbajasfiee.dto.HorarioDTO;
import org.example.altasbajasfiee.dto.MateriaHorarioDTO;
import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.*;
import org.example.altasbajasfiee.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;



@Service
public class HorarioService {

    //carga maxima de creditos por semestre
    private  static final int MAX_CREDITOS=95;

    @Autowired
    private PeriodoRepository periodoRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private DeclaracionHorarioRepository declaracionHorarioRepository;

    @Autowired
    private BloqueHorarioRepository bloqueHorarioRepository;

    @Autowired
    private ProgramaEducativoEERepository programaEducativoEERepository;

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private PeriodoService periodoService;

    //devuelve el periodo activo, si no hay devuevle error
    public Periodo periodoActivo(){
        return periodoService.periodoActivo();
    }

    //true si el alumno ya confirmo su horario de ese periodo
    public boolean yaConfirmo(Integer idAlumno, Integer idPeriodo){
        return declaracionHorarioRepository.findByAlumnoIdAlumnoAndPeriodoIdPeriodo(idAlumno, idPeriodo).isPresent();
    }

    //creditos que vale la materia de ese grupo en la carrera del alumno
    private int creditosDe(Alumno alumno, Grupo grupo){
        Integer idPrograma = alumno.getProgramaEducativo().getIdProgramaEducativo();
        Integer idEE = grupo.getExperienciaEducativa().getIdEE();
        return programaEducativoEERepository.findByProgramaEducativoIdProgramaEducativoAndExperienciaEducativaIdEE(idPrograma, idEE)
                .orElseThrow(() -> new ReglaNegocioException("Esa materia no está en el plan de tu carrera. Si la estás cursando, acude a la secretaría."))
                .getCreditos();

    }

    //true si dos bloques de horario chocan
    private boolean seTraslapan(BloqueHorario a, BloqueHorario b){
        //si no son el mismo dia, false, no hacemos nada , pq no chocan
        if(a.getDia() != b.getDia()){
            return false;
        }
        //mismo dia: chocan si a empieza antes de que termine b Y b empieza antes de que termine a
        //el resultado de esa comparacion ya es true o false, asi que se devuelve directo
        return a.getHoraInicio().isBefore(b.getHoraFin()) && b.getHoraInicio().isBefore(a.getHoraFin());

    }


    //revisa que el grupo no choque con las materias que el alumno ya cursa en el periodo y con el no pase de MAX_CREDITOS
    //lo usan el horario declarado y las siolicitudes de altas
    public void revisarChoqueYCreditos(Alumno alumno, Grupo grupo, Periodo periodo){
        //materias que el alumno cursa en el periodo osea declaras y altas ya aceptadas
        List<Inscripcion> cursando = inscripcionRepository.findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndEstado(alumno.getIdAlumno(), periodo.getIdPeriodo(), EstadoInscripcion.CURSANDO);
        //lista e los dias y horas del grupo que quiera agregar
        List<BloqueHorario> bloquesNuevos = bloqueHorarioRepository.findByGrupoIdGrupo(grupo.getIdGrupo());

        //recorre una por una las materias ya cursa
        for(Inscripcion existente : cursando){
            //trae los dias y horas de la materia existente, una sola vez por materia
            List<BloqueHorario> bloquesExistentes= bloqueHorarioRepository.findByGrupoIdGrupo(existente.getGrupo().getIdGrupo());
            //recorre cada dia de clase de materia nueva
            for (BloqueHorario nuevo : bloquesNuevos){
                //compara contra cada dia de clase de la materia existente
                for (BloqueHorario viejo : bloquesExistentes){
                    //si chocan, avisa con que materia y nrc y no guarda nada
                    if (seTraslapan(nuevo, viejo)) {

                        throw new ReglaNegocioException("Ese grupo choca en horario con "
                                + existente.getGrupo().getExperienciaEducativa().getNombreEE()
                                + " (NRC " + existente.getGrupo().getNrc() + ").");
                    }
                }
            }
        }
        //creditos que ya lleva en el semestre
        int actuales = alumnoService.calcularCreditosDelSemestre(alumno.getIdAlumno(), periodo.getIdPeriodo());
        //cuantos creditos vala la materia nueva en la carrera del alumno
        int nuevos = creditosDe(alumno, grupo);
        //si con la nueva materia pasa del maximo, se rechaza
        if(actuales +  nuevos > MAX_CREDITOS){
            throw new ReglaNegocioException("Con esta materia pasarías de " + MAX_CREDITOS + " créditos.");
        }

    }



    //agrega una materia al horario declarado del alumno, buscandola con el nrc en el periodo activo
    @Transactional
    public void declarar(Integer idAlumno, String nrcEscrito){
        Periodo periodo = periodoActivo();
        Alumno alumno = alumnoService.buscarPorId(idAlumno);

        //si el alumno ya cofirmo su horario en este periodo, ya no peude agregar materias
        if(yaConfirmo(alumno.getIdAlumno(), periodo.getIdPeriodo())){
            throw  new ReglaNegocioException("Tu horario ya está confirmado. Si hay un error, acude a la secretaría.");
        }

        //limpia el nrc, sin espacion y en mayusculas, si es true texto vacio si es false vale el nrc limpo
        String nrc= nrcEscrito== null ? "" : nrcEscrito.trim().toUpperCase();

        //si no hay nrc lo pide
        if(nrc.isEmpty()){
            throw new ReglaNegocioException("Escribe un NRC.");
        }

        //busca grupo del nrc y si no hay amnda excepcion
        Grupo grupo = grupoRepository.findByNrcAndPeriodoIdPeriodo(nrc, periodo.getIdPeriodo())
                .orElseThrow(() ->new ReglaNegocioException("No existe el NRC " + nrc + " en el periodo " + periodo.getNombrePeriodo() + "."));

        if(!grupoRepository.seOfreceACarrera(grupo.getIdGrupo(), alumno.getProgramaEducativo().getIdProgramaEducativo())){
            throw new ReglaNegocioException("El NRC " + nrc + " no corresponde a tu carrera. Revisa que sea el NRC de tu programa educativo.");
        }

        //las materias que ya agrego a su horario en este periodo
        List<Inscripcion> declaradas = inscripcionRepository.findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndDeclaradaTrue(idAlumno, periodo.getIdPeriodo());

        //revisa cada materia de la inscripcion declarada
        for(Inscripcion existente : declaradas){
            //compara el iddel grupo de la materia existente con el id del grupo que quiere agregar
            if(existente.getGrupo().getIdGrupo().equals(grupo.getIdGrupo())){
                throw new ReglaNegocioException("Ya agregaste ese NRC.");
            }

            //compara el id de la materia de la existente con el dide de la materia del grupo que quiere agregar
            if(existente.getGrupo().getExperienciaEducativa().getIdEE().equals(grupo.getExperienciaEducativa().getIdEE())){
                throw new ReglaNegocioException("Ya tienes otro grupo de esa materia (NRC " + existente.getGrupo().getNrc() + ").");
            }


        }

        //revisa choque de horario y maximo de creditos
        revisarChoqueYCreditos(alumno, grupo, periodo);

        //Ya paso todas las validaciones y crea la inscripcion
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setAlumno(alumno);
        inscripcion.setGrupo(grupo);
        inscripcion.setEstado(EstadoInscripcion.CURSANDO);
        inscripcion.setDeclarada(true);
        //la guarda en la base de datos
        inscripcionRepository.save(inscripcion);
    }

    //quitar una materia del horario declarado del alumno, solo antes de confirmar
    @Transactional
    public void quitar(Integer idAlumno, Integer idInscripcion){
        //obtiene periodo actual
        Periodo periodo = periodoActivo();

        //revisa si el alumno ya confirmo su horario en este periodo
        if(yaConfirmo(idAlumno, periodo.getIdPeriodo())){
            //si ya confirmo, no se puede cambiar
            throw new ReglaNegocioException("Tu horario ya está confirmado. Si hay un error, acude a la secretaria");
        }

        //busca la inscripcion por su id, y si no existe avisa que no esta en su horario
        Inscripcion inscripcion = inscripcionRepository.findById(idInscripcion).orElseThrow(() -> new ReglaNegocioException("Esa materia no está en tu horario."));

        //revisa que la inscripcion sea del alumno, que sea declarada y que sea del periodo activo
        boolean esSuya = inscripcion.getAlumno().getIdAlumno().equals(idAlumno)
                && Boolean.TRUE.equals(inscripcion.getDeclarada())
                && inscripcion.getGrupo().getPeriodo().getIdPeriodo().equals(periodo.getIdPeriodo());

        //si no cumple alguna de las tres, respodne igual que si no existiera
        if(!esSuya){
            throw new ReglaNegocioException("Esa materia no está en tu horario.");
        }
        //borra la inscripcion de la bd
        inscripcionRepository.delete(inscripcion);
    }



    //listar el horario
    //devulve el horario declarado del alumno con sus creditos y si ya lo confirmo
    @Transactional(readOnly = true)
    public HorarioDTO listar(Integer idAlumno){

        Periodo periodo = periodoActivo();
        Alumno alumno = alumnoService.buscarPorId(idAlumno);
        //trae las materia que el alumno agrego a su horario en este periodo
        List<Inscripcion> declaradas = inscripcionRepository.findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndDeclaradaTrue(idAlumno, periodo.getIdPeriodo());
        //crea lista vacia donde se van a ir guardadno las mateias para la pantalla
        List<MateriaHorarioDTO> materias = new ArrayList<>();
        //recorre una por una las materias que agrego
        for(Inscripcion inscripcion : declaradas){
            //guarda el grupo de esa amteria para no repetir i
            Grupo grupo = inscripcion.getGrupo();
            //crea la lista vacia de lineas de horario de esa materia
            List<String> horario = new ArrayList<>();
            //recorre cada dia de clase del grupo
            for(BloqueHorario bloque : bloqueHorarioRepository.findByGrupoIdGrupo(grupo.getIdGrupo())){
                horario.add(bloque.getDia().getNombre() + " " + bloque.getHoraInicio() + "-" + bloque.getHoraFin());
            }
            //crea el dto de la materia con sus datos y la agrega a la lista de materias
            materias.add(new MateriaHorarioDTO(
                    inscripcion.getIdInscripcion(),
                    grupo.getNrc(),
                    grupo.getExperienciaEducativa().getNombreEE(),
                    grupo.getProfesor().getNombreUsuario(),
                    grupo.getSalon(),
                    horario,
                    creditosDe(alumno, grupo)
            ));
        }
        //calcula el total de creditps del semestre del alumno
        int creditos = alumnoService.calcularCreditosDelSemestre(idAlumno, periodo.getIdPeriodo());
        //revisa si ya confrimo su horario
        boolean confirmado = yaConfirmo(idAlumno, periodo.getIdPeriodo());
        //devuelve tdo junto en un solo obj para la pantalla
        return new HorarioDTO(confirmado, creditos, materias);
    }


    @Transactional
    public void confirmar(Integer idAlumno, MotivoCeroCreditos motivo){
        Periodo periodo = periodoActivo();
        Alumno alumno = alumnoService.buscarPorId(idAlumno);
        //revisa si ya hbai confirmado antes en este periodo
        if(yaConfirmo(idAlumno, periodo.getIdPeriodo())){
            throw new ReglaNegocioException("Tu horario ya está confirmado.");
        }

        //trae las materias que agrego a su horario
        List<Inscripcion> declaradas = inscripcionRepository.findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndDeclaradaTrue(idAlumno, periodo.getIdPeriodo());

        //revisa si no agrego ninguna materia y tampoo dijo porque
        if(declaradas.isEmpty() && motivo == null){
            //si no hay materias ni motivo, le pide una de las dos cosas
            throw new ReglaNegocioException("Agrega al menos una materia o indica por qué no tienes materias inscritas.");
        }

        //si si teine materias, el motivo no aplica y se deja vacia
        if (!declaradas.isEmpty()) {
            motivo= null;
        }

        //crea la declaracion nueva vacia
        DeclaracionHorario declaracion = new DeclaracionHorario();
        declaracion.setAlumno(alumno);
        declaracion.setPeriodo(periodo);
        declaracion.setFechaConfirmacion(periodoService.ahora());
        declaracion.setMotivoCeroCreditos(motivo);
        //la guarda en la bd, queda fijo el horario
        declaracionHorarioRepository.save(declaracion);
    }
}
