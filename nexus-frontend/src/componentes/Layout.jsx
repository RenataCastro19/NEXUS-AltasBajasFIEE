import {Outlet} from "react-router-dom";
import Encabezado from "./Encabezado.jsx";
import Pie from "./Pie.jsx";



export default function Layout() {
    return(
        <div className="marco">
            <Encabezado/>
            <main className="marco__contenido">
                <Outlet/>
            </main>
            <Pie/>
        </div>
    );
}