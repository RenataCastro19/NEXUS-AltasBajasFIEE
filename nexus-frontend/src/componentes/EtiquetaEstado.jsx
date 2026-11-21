/*
* El sello que meustra el estado de una solicitud, como los de una ventanilla
* */


/*obj que traduce el texto del back al texto que se muestra*/
const TEXTOS ={ PENDIENTE: "Pendiente", ACEPTADA: "Aceptada", RECHAZADA: "Rechazada"};

export default function EtiquetaEstado({ estado }) {
    return <span className={"sello sello--" + estado.toLowerCase()}>{TEXTOS[estado]}</span>;
}