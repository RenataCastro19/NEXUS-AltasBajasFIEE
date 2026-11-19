import { Routes, Route, Navigate } from "react-router-dom";
import Layout from "./componentes/Layout.jsx";
import PanelEstudiante from "./vistas/estudiante/PanelEstudiante.jsx";
import PanelSecretario from "./vistas/secretario/PanelSecretario.jsx";

export default function App() {
    return (
        <Routes>
            <Route element={<Layout />}>
                <Route path="/estudiante" element={<PanelEstudiante />} />
                <Route path="/secretario" element={<PanelSecretario />} />
                <Route path="*" element={<Navigate to="/estudiante" replace />} />
            </Route>
        </Routes>
    );
}