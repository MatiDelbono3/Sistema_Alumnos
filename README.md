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

**Listar registros**

```java
List<Asistencias> asistencias = new ArrayList<>();
String sql = "SELECT id, alumno_id, curso_id, fecha, estado FROM asistencias";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            asistencias.add(mapAsistencia(rs));
        }
    }
}
return asistencias;
```

`mapAsistencia` representa un método privado que construye un DTO leyendo las columnas de la fila actual. Una lista sin coincidencias se devuelve vacía.

**Buscar un registro por identificador**

```java
String sql = "SELECT id, alumno_id, curso_id, fecha, estado FROM asistencias WHERE id = ?";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setInt(1, id);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return mapAsistencia(rs);
        }
    }
}
return null;
```

**Modificar un registro**

```java
String sql = "UPDATE asistencias SET alumno_id = ?, curso_id = ?, fecha = ?, estado = ? WHERE id = ?";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setString(1, asistencia.getIdAlumno());
    ps.setString(2, asistencia.getIdCurso());
    ps.setDate(3, Date.valueOf(asistencia.getFecha()));
    ps.setString(4, asistencia.getEstado());
    ps.setInt(5, Integer.parseInt(asistencia.getId()));
    int filasAfectadas = ps.executeUpdate();
    return filasAfectadas > 0;
}
```

El valor de `executeUpdate()` indica cuántas filas informó el controlador JDBC que fueron modificadas. Según el controlador y su configuración, actualizar una fila con los mismos valores puede informar cero; si se necesita distinguir ese caso de un ID inexistente, hay que hacer una comprobación explícita de existencia.

**Comprobar existencia**

```java
String sql = "SELECT 1 FROM estudiantes WHERE id = ? LIMIT 1";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setInt(1, idAlumno);
    try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
    }
}
```

Seleccionar la constante `1` y limitar a una fila permite comprobar existencia sin recuperar todos los campos del registro.

**Contar registros**

```java
String sql = "SELECT COUNT(*) FROM asistencias WHERE alumno_id = ? AND curso_id = ?";
try (Connection conexion = cn.Connect();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setString(1, idAlumno);
    ps.setString(2, idCurso);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    }
}
throw new SQLException("No se pudo contar las asistencias.");
```

Los criterios se parametrizan igual que en cualquier otra consulta y el `COUNT(*)` devuelve el total como un valor escalar.

**Combinar tablas o filtros opcionales**

Los `JOIN` permiten devolver datos relacionados en una sola consulta. Si hay filtros opcionales, el SQL se construye añadiendo únicamente las condiciones presentes y cada valor sigue vinculándose mediante `PreparedStatement`; no se concatena directamente el contenido ingresado por el usuario.

### Límites de responsabilidad y cuidado

- El DAO no decide reglas como si un alumno puede inscribirse, si hay cupo o si una nota aprueba; esas decisiones pertenecen al servicio. El DAO sí puede ejecutar las consultas que el servicio necesita para aplicar esas reglas.
- Las transacciones son necesarias cuando varias escrituras deben confirmarse o revertirse como una unidad. No todas las operaciones DAO actuales usan transacciones explícitas; al agregar una operación que modifica varias tablas de forma dependiente, debe revisarse y garantizarse atomicidad.
- Los nombres de tablas, columnas y tipos de parámetros deben coincidir con el esquema MySQL real. Como el esquema de la base utilizada localmente no está versionado aquí, cualquier cambio estructural debe coordinarse también con esa base.