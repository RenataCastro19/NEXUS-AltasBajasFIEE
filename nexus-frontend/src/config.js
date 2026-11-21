/*
  CONFIG: datos fijos que usa toda la aplicación, escritos en un solo lugar.
  - API: dirección del backend. Si el sistema se sube a otro servidor, solo se cambia aquí.
  - ID_PERIODO y NOMBRE_PERIODO: periodo cuya oferta se muestra.
  - ID_ALUMNO_INICIAL, ID_SECRETARIO_INICIAL y MOMENTO_DEMO: valores TEMPORALES para el panel de pruebas,
    porque aún no existe el inicio de sesión. Se eliminarán cuando el usuario se identifique al entrar.
  Es el equivalente a application.properties en Spring.
*/

export const API = "http://localhost:8080/api";
export const ID_PERIODO = 9;
export const NOMBRE_PERIODO = "202701";
export const ID_ALUMNO_INICIAL = 1;
export const ID_SECRETARIO_INICIAL = 6;
export const MOMENTO_DEMO = "2026-08-21T10:00:00";
