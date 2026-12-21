# Sistema_Alumnos

## Mecánica de los métodos DAO

Los DAO (objetos de acceso a datos) encapsulan las consultas a la base de datos. En este proyecto, cada método DAO se ocupa de ejecutar SQL y convertir los resultados en valores simples o DTOs; las reglas de negocio y validaciones de entrada corresponden a los servicios, y la interacción con la persona usuaria corresponde a las vistas.

### Secuencia habitual

1. **Definir la operación de persistencia.** Determinar qué entidad y tabla intervienen, qué datos necesita la consulta y qué devolverá el método.
2. **Preparar SQL parametrizado.** Usar `?` para los valores que provienen de la aplicación. Evitar concatenar esos valores en la consulta.
3. **Abrir los recursos JDBC.** Obtener una conexión con `Connections.Connect()` y crear un `PreparedStatement` dentro de bloques `try-with-resources`, para que conexión, sentencia y resultados se cierren incluso si ocurre un error.
4. **Vincular parámetros.** Asignar cada valor al marcador correspondiente con el tipo JDBC adecuado (`setInt`, `setString`, `setDate`, `setBigDecimal`, `setNull`, etc.). Los índices de parámetros comienzan en 1 y deben seguir el orden de los `?`.
5. **Ejecutar y leer el resultado.** Las consultas que devuelven filas usan `executeQuery()` y recorren el `ResultSet`; las inserciones, modificaciones y eliminaciones usan `executeUpdate()`.
6. **Mapear y devolver.** Convertir cada fila en un DTO, o devolver un valor escalar/booleano que represente el resultado. Si una búsqueda por identificador no encuentra filas, el DAO devuelve `null`; una lista sin coincidencias se devuelve vacía.
7. **Propagar errores de persistencia.** Los métodos declaran `throws SQLException` para que la capa de servicio o la vista gestione el fallo de forma explícita, en vez de ocultarlo en el DAO.

### Patrones de consulta

**Insertar un registro**

```java
String sql = "INSERT INTO asistencias (alumno_id, curso_id, fecha, estado) VALUES (?, ?, ?, ?)";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setString(1, asistencia.getIdAlumno());
    ps.setString(2, asistencia.getIdCurso());
    ps.setDate(3, Date.valueOf(asistencia.getFecha()));
    ps.setString(4, asistencia.getEstado());
    return ps.executeUpdate() == 1;
}
```

**Buscar y mapear filas**

```java
String sql = "SELECT id, alumno_id, curso_id, fecha, estado FROM asistencias WHERE id = ?";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setInt(1, id);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            Asistencias asistencia = new Asistencias();
            asistencia.setId(rs.getString("id"));
            asistencia.setIdAlumno(rs.getString("alumno_id"));
            asistencia.setIdCurso(rs.getString("curso_id"));
            asistencia.setFecha(rs.getDate("fecha").toLocalDate());
            asistencia.setEstado(rs.getString("estado"));
            return asistencia;
        }
    }
}
return null;
```

Para listar o buscar varios elementos, se crea una lista antes de ejecutar la consulta y se agrega un DTO por cada fila del `ResultSet`. Cuando varias consultas devuelven las mismas columnas, conviene centralizar el mapeo en un método privado para mantenerlo consistente.

**Modificar o eliminar**

Se usa una sentencia `UPDATE` o `DELETE` parametrizada y se comprueba el número de filas afectadas mediante el entero devuelto por `executeUpdate()`. Ese valor permite distinguir si se modificó o eliminó algún registro.

**Comprobar existencia o contar**

Para comprobar existencia, una consulta `SELECT 1 ... LIMIT 1` y `rs.next()` evita cargar una entidad completa. Para contar registros, se usa `SELECT COUNT(*)` y se lee el resultado numérico.

**Combinar tablas o filtros opcionales**

Los `JOIN` permiten devolver datos relacionados en una sola consulta. Si hay filtros opcionales, el SQL se construye añadiendo únicamente las condiciones presentes y cada valor sigue vinculándose mediante `PreparedStatement`; no se concatena directamente el contenido ingresado por el usuario.

### Límites de responsabilidad y cuidado

- El DAO no decide reglas como si un alumno puede inscribirse, si hay cupo o si una nota aprueba; esas decisiones pertenecen al servicio. El DAO sí puede ejecutar las consultas que el servicio necesita para aplicar esas reglas.
- Las transacciones son necesarias cuando varias escrituras deben confirmarse o revertirse como una unidad. No todas las operaciones DAO actuales usan transacciones explícitas; al agregar una operación que modifica varias tablas de forma dependiente, debe revisarse y garantizarse atomicidad.
- Los nombres de tablas, columnas y tipos de parámetros deben coincidir con el esquema MySQL real. Como el esquema de la base utilizada localmente no está versionado aquí, cualquier cambio estructural debe coordinarse también con esa base.