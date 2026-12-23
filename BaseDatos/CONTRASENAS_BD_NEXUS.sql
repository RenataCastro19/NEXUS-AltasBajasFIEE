-- Agrega la columna de contraseña a las dos tablas de personas que pueden entrar.
-- 100 caracteres: un hash de BCrypt mide 60; queda margen.
ALTER TABLE Alumno ADD COLUMN Contrasena VARCHAR(100);
ALTER TABLE Usuario ADD COLUMN Contrasena VARCHAR(100);

-- Contraseña de prueba "nexus123" para todos, YA CIFRADA con BCrypt.
-- Nunca se guarda el texto "nexus123": solo este hash, que no se puede revertir.
UPDATE Alumno SET Contrasena = '$2a$10$En1HuoHvMmO6b8WaxdydyuiVXbriOWl1uKPQkvtz.j2I7AtzG30dG';
UPDATE Usuario SET Contrasena = '$2a$10$En1HuoHvMmO6b8WaxdydyuiVXbriOWl1uKPQkvtz.j2I7AtzG30dG';

-- Ahora que todos tienen contraseña, se vuelve obligatoria.
ALTER TABLE Alumno ALTER COLUMN Contrasena SET NOT NULL;
ALTER TABLE Usuario ALTER COLUMN Contrasena SET NOT NULL;