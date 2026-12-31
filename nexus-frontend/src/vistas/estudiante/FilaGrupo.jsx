/*
* FILA GRUPO dibuja un grupo de la oferta como un renglon del catalgoo, recibe el grupo como prop desde PanelEstudiante.
* el prop es un dato que un componente le pasa a otro
* */


export default function FilaGrupo({ grupo, alSolicitar, puedeSolicitar }) {
    return (

        <li className= "renglon">
            {/*COLUMNA 1 el nrc con una etiqueta pequeña arriba */}
            <div className="renglon__nrc">
                <span>NRC</span>
                {grupo.nrc}
            </div>
            {/*COLUMNA 2 nombre de la materia y profesor*/}
            <div className= "renglon__materia">
                <h3>{grupo.nombreEE}</h3>
                <p>{grupo.nombreProfesor}</p>
            </div>

            {/*COLUMNA 3 horario salon y cupo*/}
            <div className= "renglon__horario">
                {grupo.horarios.map((h) => (
                <p key={h}>{h}</p>
                ))}
                <p className="renglon__salon">
                    Salón {grupo.salon} - Cupo {grupo.cupoMax}
                </p>
            </div>

            {/*COLUMNA 4 el boton*/}
            {/*se desactiva el boton si la ventana del alumno esta cerrada*/}
            <div className="renglon__accion">
                <button className="boton boton--verde" onClick={alSolicitar} disabled={!puedeSolicitar}>
                    Solicitar alta
                </button>
            </div>

        </li>
    )
}








