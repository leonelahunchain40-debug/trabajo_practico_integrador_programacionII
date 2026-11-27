# Trabajo Práctico Integrador – Programación II

## Integrantes
- Leonel Ignacio Ahunchaín

## Creación de la base de datos

1. Abrir una terminal de MySQL
2. Ejecutar el archivo "database/instituto.sql", que contiene la estructura y los datos necesarios para la base de datos
3. Verificar que se haya creado correctamente la base de datos "instituto"

## Configuración de la conexión

Crear un archivo llamado "config.properties" en la carpeta raíz del proyecto y configurar las credenciales de MySQL:

## Properties
db.url=jdbc:mysql://localhost:3306/instituto
db.user=root
db.password=TU_CONTRASEÑA


Reemplazar "TU_CONTRASEÑA" por la contraseña que corresponde a tu usuario de MySQL.

## Ejecución del programa

1. Abrir la carpeta del proyecto desde Visual Studio Code
2. Verificar que las dependencias JDBC estén disponibles en la carpeta ".vscode"
3. Configurar las credenciales de conexión en "config.properties"
4. Ejecutar la clase "VentanaPrincipal.java"

## Estructura del proyecto

- "src/": contiene las clases Java del sistema
- "database/": contiene el script SQL para crear la base de datos
- "lib/": contiene las dependencias necesarias
- ".gitignore": excluye archivos compilados y configuraciones privadas
- "README.md": documentación del proyecto


====================================================================
PREGUNTAS PARA EL README
====================================================================

1-  Si dos personas intentan inscribirse al mismo tiempo en el último lugar disponible, ambas podrían consultar que    todavía hay cupo,y podrían intentar ocupar ese mismo lugar, quedando asi los 2 inscriptos al curso que le quedaba solo un ultimo cupo.

2- 

String sql = """
    SELECT a.dni, a.nombre, a.apellido, a.correo
    FROM inscripciones i
    JOIN alumnos a ON i.alumno_dni = a.dni
    WHERE i.curso_codigo = ?
    ORDER BY a.apellido, a.nombre
""";

PreparedStatement ps = conexion.prepareStatement(sql);
ps.setString(1, codigoCurso);

=== Utilizamos PreparedStatement para ejecutar consultas SQL con parámetros, como al buscar los alumnos inscriptos en un curso mediante su código. El signo de pregunta (?) se reemplaza por el valor ingresado, de forma segura. Si hubiéramos concatenado directamente lo que escribe el usuario, podríamos permitir una inyección SQL, modificando la consulta original y comprometiendo la seguridad de la base de datos.


3- Decidí ubicar la regla del cupo dentro de InscripcionDAO; antes de registrar una inscripción, consultamos cuántos alumnos están inscriptos y comparamos esa cantidad con el cupo máximo del curso. Si el cupo está completo, se lanza una excepción y no se realiza la inscripción.Elegí esta ubicación para que el control esté centralizado y evitar depender únicamente de la ventana.