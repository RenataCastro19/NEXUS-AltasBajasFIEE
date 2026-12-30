import { useState } from "react";

export default function TarjetaMateria({ materia, color, alQuitar, enviando }) {

    const [volteada, setVolteada ]= useState(false);


    return (
        <article className={"tarjeta tarjeta--" + color}>
            <button
                type="button"
                className="tarjeta__cara"
                onClick={() => setVolteada(!volteada)}
                aria-pressed={volteada}
                >
                <h3 className="tarjeta__titulo">{materia.materia}</h3>

                {!volteada ? (
                    <div className="tarjeta__cuerpo">
                        <p className="tarjeta__profesor">Académico. {materia.profesor}</p>
                        {materia.horario.map((h) => (
                            <p key={h}>{h}</p>
                        ))}
                        {materia.horario.length === 0 && <p>Sin horario fijo</p>}
                        <span className="tarjeta__etiqueta">Salón {materia.salon}</span>
                    </div>
                ) : (
                    <div className="tarjeta__cuerpo">
                        <p>NRC: {materia.nrc}</p>
                        <p>Créditos en tu carrera: {materia.creditos}</p>
                        <p className="tarjeta__pista">Toca de nuevo para regresar.</p>
                        <span className="tarjeta__etiqueta">{materia.creditos} créditos</span>
                    </div>
                )}
            </button>

            {volteada && alQuitar && (
                <button
                    type="button"
                    className="boton boton--borde-rojo boton--chico tarjeta__quitar"
                    onClick={alQuitar}
                    disabled={enviando}
                >
                    Quitar materia
                </button>
            )}
        </article>
    );

}