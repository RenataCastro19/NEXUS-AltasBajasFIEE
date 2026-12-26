//aqui se definen las rutas, o sea que apntalal se dibuja en cada direccion


import { Routes, Route, Navigate } from "react-router-dom";
import Layout from "./componentes/Layout.jsx";
import PantallaLogin from "./vistas/login/PantallaLogin.jsx";
import PanelEstudiante from "./vistas/estudiante/PanelEstudiante.jsx";
import PanelSecretario from "./vistas/secretario/PanelSecretario.jsx";
import RutaProtegida from "./sesion/RutaProtegida.jsx";
import PantallaRegistro from "./vistas/login/PantallaRegistro.jsx";
import PantallaConfirmarCodigo from "./vistas/login/PantallaConfirmarCodigo.jsx";

export default function App() {
    return (
        <Routes>
            <Route path="/login" element={<PantallaLogin/>}/>
            <Route path="/registro" element={<PantallaRegistro/>}/>
            <Route path="/registro/confirmar" element={<PantallaConfirmarCodigo />} />

            <Route element={<RutaProtegida />}>
                <Route element={<Layout />}>
                    <Route element={<RutaProtegida tipo="ALUMNO" />}>
                        <Route path="/estudiante" element={<PanelEstudiante />} />
                    </Route>

                    <Route element={<RutaProtegida tipo="SECRETARIO" />}>
                        <Route path="/secretario" element={<PanelSecretario />} />
                    </Route>
            </Route>


            </Route>
            <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
    );
}