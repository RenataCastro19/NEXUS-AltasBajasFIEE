import { NavLink } from "react-router-dom";

export default function Encabezado() {
    return (
        <header className="encabezado">
            <div className="encabezado__franja">
                <div className="contenedor">Región Veracruz · Facultad de Ingeniería Eléctrica y Electrónica</div>
            </div>

            <div className="contenedor encabezado__marca">
                <p className="marca__nombre">NEXUS</p>
                <p className="marca__lema">Sistema de altas y bajas de experiencias educativas</p>
            </div>

            <nav className="menu">
                <div className="contenedor menu__fila">
                    <NavLink className={({ isActive }) => "menu__enlace" + (isActive ? " activo" : "")} to="/estudiante">
                        Estudiantes
                    </NavLink>
                    <NavLink className={({ isActive }) => "menu__enlace" + (isActive ? " activo" : "")} to="/secretario">
                        Secretario
                    </NavLink>
                </div>
            </nav>
        </header>
    );
}