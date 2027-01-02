/*
* tabla con las solicitudes que esperan la respuesta del secretario.
*
* */


export default function TablaPendientes({ solicitudes, enProceso, alResolver}) {
    return (
        <table className="tabla">
            <thead>
            <tr>
                <th>Folio</th>
                <th>Matrícula</th>
                <th>Alumno</th>
                <th>Experiencia educativa</th>
                <th>Tipo</th>
                <th>Fecha</th>
                <th className="tabla__acciones">Decisión</th>
            </tr>
            </thead>
            <tbody>
            {solicitudes.map((s) => {
                const bloqueada = enProceso === s.idSolicitudDetalle;

                return (
                    <tr key={s.idSolicitudDetalle}>
                        <td className="tabla__folio">{s.idSolicitudDetalle}</td>
                        <td>{s.matricula}</td>
                        <td>{s.nombreAlumno}</td>
                        <td>
                            <strong>{s.nombreEE}</strong>
                            <span className="tabla__nrc">NRC {s.nrc}</span>
                        </td>
                        <td>{s.tipoSolicitud}</td>
                        <td>{s.fechaSolicitud}</td>
                        <td className="tabla__acciones">
                            <button
                                className="boton boton--verde boton--chico"
                                disabled={bloqueada}
                                onClick={() => alResolver(s, "aceptar")}>Aceptar
                            </button>

                            <button className="boton boton--borde-rojo boton--chico"
                            disabled={bloqueada}
                            onClick={() => alResolver(s, "rechazar")}
                            >Rechazar
                            </button>
                        </td>
                    </tr>
                );
            })}
            </tbody>
        </table>
    );
}

