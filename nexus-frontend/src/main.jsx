import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "@fontsource-variable/cabin";
import "./estilos/variables.css";
import "./estilos/base.css";
import "./estilos/componentes.css";
import App from "./App.jsx";
//el Provider de la sesión; va entre llaves porque se exporta con nombre
import {SesionProvider} from "./sesion/SesionContext.jsx";
import {BrowserRouter} from "react-router-dom";

createRoot(document.getElementById("root")).render(
    <StrictMode>
        <BrowserRouter>
            <SesionProvider>
                <App />
            </SesionProvider>
        </BrowserRouter>
    </StrictMode>
);