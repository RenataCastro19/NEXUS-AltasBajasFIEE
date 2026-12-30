/*
* ESTE ES UNA FRANJA DE MENSAJE FIJA EN LA APRTE DE ABAJO DE LA PANTALLA, MUESTRA EL RESULTADO
* DE UNA ACCION, VERDE SI SALIO BINE O ROJA SI ALGO FALLA
* */

export default function Aviso({ aviso, alCerrar}) {
    if(!aviso) return null;

    return (
        <div className={"aviso aviso--" + aviso.tipo} role="status">
            <div className="contenedor aviso__fila">
            <p>
                <strong>{aviso.tipo=== "ok" ? "Listo." : "No se pudo completar."}</strong>
                {" "}
                {aviso.texto}
            </p>
                <button className="aviso__cerrar" onClick={alCerrar}>
                    Cerrar
                </button>
            </div>
        </div>
    );
}












