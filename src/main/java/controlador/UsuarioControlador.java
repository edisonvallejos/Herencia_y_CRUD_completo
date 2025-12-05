/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.ConexionBDD;
import modelo.PersonaModelo;
import modelo.UsuarioModelo;
import vista.PersonaUsuarioVista;
import vista.UsuarioVista;

/**
 *
 * @author hp
 */
public class UsuarioControlador {
    //ATRIBUTOS
    private UsuarioModelo modelo;
    private PersonaUsuarioVista vista;
    
    //CONSTRUCTORES

    public UsuarioControlador() {
    }

    public UsuarioControlador(UsuarioModelo modelo, PersonaUsuarioVista vista) {
        this.modelo = modelo;
        this.vista = vista;
    }
    //MÉTODOS
    public void generarUsuario(){
        // RECUPERAR LA INFORMACIÓN DEL FRONTEND

        String alias = vista.getTxtAlias().trim();
        String clave = vista.getTxtClave().trim();
        String cedula = vista.getTxtCedula().trim();
        String nombre = vista.getTxtNombres().trim();
   
        String direccion= vista.getTxtDireccion();
        String edad=vista.getTxtEdad();
        
    
   
        
        //COMPROBAR LOS DATOS INGRESADOS POR EL USUARIO
        //OR u O ->||
        //AND o y -> &&
        // VALIDACIÓN CORRECTA: campos vacíos 
        if (alias.isEmpty() || clave.isEmpty()) 
         {
        vista.mostrarMensaje("Todos los campos son obligatorios. Por favor complételos.");
        return;
        }

    //  SI TODO ESTÁ CORRECTA INICIALIZAMOS EL MODELO
        PersonaModelo nuevaPersona=new PersonaModelo();
        UsuarioModelo nuevoUsuario=new UsuarioModelo();
        nuevoUsuario.setAlias(alias);
        nuevoUsuario.setClave(clave);
        nuevaPersona.setNombres(nombre);
        nuevaPersona.setDireccion(direccion);
        nuevaPersona.setEdad(Integer.parseInt(edad));
        nuevaPersona.setCedula(cedula);
        nuevaPersona.insertarPersona(nuevaPersona);
        nuevoUsuario.insertarUsuario(nuevaPersona);
        
        vista.setCampoResultado(nuevoUsuario.toString());

    }
    
    // MÉTODO PARA BUSCAR USUARIO (usa la cédula del campo del formulario)
public void buscarUsuario() {
    // 1. Obtener la cédula del campo que ya existe en el formulario
    String cedulaBuscar = vista.getTxtCedula().trim();
    
    // 2. Validar que no esté vacío
    if (cedulaBuscar.isEmpty()) {
        vista.mostrarMensaje("Por favor ingrese una cédula en el campo 'Cédula' para buscar.");
        return;
    }
    
    // 3. Validar formato de cédula (10 dígitos)
    if (cedulaBuscar.length() != 10) {
        vista.mostrarMensaje("La cédula debe tener exactamente 10 dígitos.");
        return;
    }
    
    // 4. Validar que sea numérica
    if (!cedulaBuscar.matches("\\d+")) {
        vista.mostrarMensaje("La cédula solo debe contener números.");
        return;
    }
    
    // 5. Buscar usando una consulta JOIN
    buscarConJoin(cedulaBuscar);
}

// MÉTODO DE BÚSQUEDA CON JOIN
private void buscarConJoin(String cedula) {
    try {
        ConexionBDD conexion = new ConexionBDD();
        Connection conn = conexion.conectar();
        
        if (conn != null) {
            // Consulta que obtiene persona y usuario en una sola búsqueda
            String sql = "SELECT " +
                        "p.idPersonas, p.Nombres, p.Cedula, p.Direccion, p.Edad, " +
                        "u.idUsuarios, u.Alias, u.Contrasenia " +
                        "FROM personas p " +
                        "LEFT JOIN usuarios u ON p.idPersonas = u.FK_IdPersona " +
                        "WHERE p.Cedula = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, cedula);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // PERSONA ENCONTRADA - Llenar todos los campos del formulario
                vista.setTxtNombre(rs.getString("Nombres"));
                vista.setTxtCedula(rs.getString("Cedula"));
                vista.setTxtDireccion(rs.getString("Direccion"));
                vista.setTxtEdad(String.valueOf(rs.getInt("Edad")));
                vista.setTxtIdPersona(String.valueOf(rs.getInt("idPersonas")));
                
                // VERIFICAR SI TIENE USUARIO REGISTRADO
                String alias = rs.getString("Alias");
                if (alias != null && !alias.isEmpty()) {
                    // TIENE USUARIO - Llenar campos de usuario
                    vista.setTxtAlias(alias);
                    vista.setTxtClave(rs.getString("Contrasenia"));
                    vista.setTxtIdUsuario(String.valueOf(rs.getInt("idUsuarios")));
                    
                    // Mostrar mensaje de éxito
                    String resultado = "\n=== USUARIO ENCONTRADO ===\n" +
                                     "ID Persona: " + rs.getInt("idPersonas") + "\n" +
                                     "ID Usuario: " + rs.getInt("idUsuarios") + "\n" +
                                     "Nombre: " + rs.getString("Nombres") + "\n" +
                                     "Cédula: " + rs.getString("Cedula") + "\n" +
                                     "Dirección: " + rs.getString("Direccion") + "\n" +
                                     "Edad: " + rs.getInt("Edad") + "\n" +
                                     "Alias: " + alias + "\n" +
                                     "==========================";
                    vista.setCampoResultado(resultado);
                } else {
                    
                    vista.setTxtAlias("");
                    vista.setTxtClave("");
                    vista.setTxtIdUsuario("");
                    
                    String resultado = "\n=== PERSONA ENCONTRADA ===\n" +
                                     "ID Persona: " + rs.getInt("idPersonas") + "\n" +
                                     "Nombre: " + rs.getString("Nombres") + "\n" +
                                     "Cédula: " + rs.getString("Cedula") + "\n" +
                                     "Dirección: " + rs.getString("Direccion") + "\n" +
                                     "Edad: " + rs.getInt("Edad") + "\n" +
                                     "ESTADO: No tiene usuario registrado\n" +
                                     "==========================";
                    vista.setCampoResultado(resultado);
                    vista.mostrarMensaje("Persona encontrada, pero no tiene usuario registrado.");
                }
            } else {
                // NO ENCONTRADO
                vista.mostrarMensaje("No se encontró ninguna persona con cédula: " + cedula);
               
            }
            
            rs.close();
            stmt.close();
            conn.close();
        }
    } catch (SQLException e) {
        vista.mostrarMensaje("Error al conectar con la base de datos: " + e.getMessage());
    }
}
    
    
// MÉTODO PARA LIMPIAR TODOS LOS CAMPOS DEL FORMULARIO
public void limpiarFormulario() {
    // Limpiar todos los campos en la vista
    vista.limpiarCamposCompletos();
    
    // Mostrar mensaje
    vista.mostrarMensaje("Formulario limpiado. Listo para nuevo registro.");
    
}



// MÉTODO PARA ACTUALIZAR USUARIO EXISTENTE
public void actualizarUsuario() {
    // 1. Verificar que haya un ID de persona
    int idPersona = vista.getIdPersona();
    int idUsuario = vista.getIdUsuario();
    
    if (idPersona == 0) {
        vista.mostrarMensaje("No hay datos para actualizar. Primero busque un usuario.");
        return;
    }
    
    // 2. Recuperar datos actualizados del formulario
    String nuevoNombre = vista.getTxtNombres().trim();
    String nuevaCedula = vista.getTxtCedula().trim();
    String nuevaDireccion = vista.getTxtDireccion().trim();
    String nuevaEdadStr = vista.getTxtEdad().trim();
    String nuevoAlias = vista.getTxtAlias().trim();
    String nuevaClave = vista.getTxtClave().trim();
    
    // 3. Validar campos obligatorios
    if (nuevoNombre.isEmpty() || nuevaCedula.isEmpty() || nuevaDireccion.isEmpty()) {
        vista.mostrarMensaje("Nombre, Cédula y Dirección son obligatorios.");
        return;
    }
    
    // 4. Validar edad
    int nuevaEdad;
    try {
        nuevaEdad = Integer.parseInt(nuevaEdadStr);
        if (nuevaEdad <= 0) {
            vista.mostrarMensaje("La edad debe ser mayor a 0.");
            return;
        }
    } catch (NumberFormatException e) {
        vista.mostrarMensaje("La edad debe ser un número válido.");
        return;
    }
    
    // 5. Validar cédula (si se cambió la cédula, validar formato)
    if (nuevaCedula.length() != 10) {
        vista.mostrarMensaje("La cédula debe tener 10 dígitos.");
        return;
    }
    
    // 6. Validar que la nueva cédula no exista en otra persona (si cambió la cédula)
    String cedulaOriginal = obtenerCedulaOriginal(idPersona);
    if (!cedulaOriginal.equals(nuevaCedula)) {
        if (cedulaExisteEnOtraPersona(nuevaCedula, idPersona)) {
            vista.mostrarMensaje("La cédula " + nuevaCedula + " ya existe en otro registro.");
            return;
        }
        
        // Validar formato de cédula ecuatoriana
        PersonaModelo pm = new PersonaModelo();
        if (!pm.validarCedula(nuevaCedula)) {
            vista.mostrarMensaje("La nueva cédula no es válida.");
            return;
        }
    }
    
    // 7. Validar campos de usuario (si existe usuario)
    if (idUsuario > 0) {
        if (nuevoAlias.isEmpty() || nuevaClave.isEmpty()) {
            vista.mostrarMensaje("Alias y Clave son obligatorios para usuario.");
            return;
        }
    }
    
    // 8. Confirmar actualización
    int confirmacion = javax.swing.JOptionPane.showConfirmDialog(
        vista,
        "¿Está seguro de actualizar los datos?",
        "Confirmar actualización",
        javax.swing.JOptionPane.YES_NO_OPTION
    );
    
    if (confirmacion != javax.swing.JOptionPane.YES_OPTION) {
        return;
    }
    
    // 9. Ejecutar actualización
    boolean exitoPersona = actualizarPersonaEnBD(idPersona, nuevoNombre, nuevaCedula, nuevaDireccion, nuevaEdad);
    boolean exitoUsuario = false;
    
    if (exitoPersona && idUsuario > 0) {
        exitoUsuario = actualizarUsuarioEnBD(idUsuario, nuevoAlias, nuevaClave, idPersona);
    }
    
    //  Mostrar resultados
    if (exitoPersona) {
        String mensaje = "Persona actualizada correctamente.";
        if (exitoUsuario) {
            mensaje += "\nUsuario actualizado correctamente.";
        } else if (idUsuario > 0) {
            mensaje += "\nError al actualizar usuario.";
        }
        vista.mostrarMensaje(mensaje);
        
        // Mostrar datos actualizados
        UsuarioModelo usuarioActualizado = new UsuarioModelo();
        usuarioActualizado.setAlias(nuevoAlias);
        usuarioActualizado.setClave(nuevaClave);
        vista.setCampoResultado("\n=== DATOS ACTUALIZADOS ===\n" +
                              "Nombre: " + nuevoNombre + "\n" +
                              "Cédula: " + nuevaCedula + "\n" +
                              "Dirección: " + nuevaDireccion + "\n" +
                              "Edad: " + nuevaEdad + "\n" +
                              "Alias: " + nuevoAlias + "\n" +
                              "==========================");
    } else {
        vista.mostrarMensaje("Error al actualizar los datos.");
    }
}

// MÉTODO PARA OBTENER LA CÉDULA ORIGINAL DE LA PERSONA
private String obtenerCedulaOriginal(int idPersona) {
    try {
        ConexionBDD conexion = new ConexionBDD();
        Connection conn = conexion.conectar();
        
        String sql = "SELECT Cedula FROM personas WHERE idPersonas = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idPersona);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getString("Cedula");
        }
        
        rs.close();
        stmt.close();
        conn.close();
    } catch (SQLException e) {
        System.out.println("Error al obtener cédula original: " + e.getMessage());
    }
    return "";
}

// MÉTODO PARA VERIFICAR SI LA CÉDULA YA EXISTE EN OTRA PERSONA
private boolean cedulaExisteEnOtraPersona(String cedula, int idPersonaActual) {
    try {
        ConexionBDD conexion = new ConexionBDD();
        Connection conn = conexion.conectar();
        
        String sql = "SELECT COUNT(*) as total FROM personas WHERE Cedula = ? AND idPersonas != ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, cedula);
        stmt.setInt(2, idPersonaActual);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total") > 0;
        }
        
        rs.close();
        stmt.close();
        conn.close();
    } catch (SQLException e) {
        System.out.println("Error al verificar cédula: " + e.getMessage());
    }
    return false;
}

// MÉTODO PARA ACTUALIZAR PERSONA EN LA BASE DE DATOS
private boolean actualizarPersonaEnBD(int idPersona, String nombre, String cedula, String direccion, int edad) {
    try {
        ConexionBDD conexion = new ConexionBDD();
        Connection conn = conexion.conectar();
        
        String sql = "UPDATE personas SET " +
                    "Nombres = ?, " +
                    "Cedula = ?, " +
                    "Direccion = ?, " +
                    "Edad = ? " +
                    "WHERE idPersonas = ?";
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, nombre);
        stmt.setString(2, cedula);
        stmt.setString(3, direccion);
        stmt.setInt(4, edad);
        stmt.setInt(5, idPersona);
        
        int filasAfectadas = stmt.executeUpdate();
        
        stmt.close();
        conn.close();
        
        return filasAfectadas > 0;
    } catch (SQLException e) {
        vista.mostrarMensaje("Error al actualizar persona: " + e.getMessage());
        return false;
    }
}

// MÉTODO PARA ACTUALIZAR USUARIO EN LA BASE DE DATOS
private boolean actualizarUsuarioEnBD(int idUsuario, String alias, String clave, int idPersona) {
    try {
        ConexionBDD conexion = new ConexionBDD();
        Connection conn = conexion.conectar();
        
        // Verificar si ya existe usuario para esta persona
        if (idUsuario == 0) {
            // Crear nuevo usuario si no existe
            String sqlInsert = "INSERT INTO usuarios (Alias, Contrasenia, FK_IdPersona) VALUES (?, ?, ?)";
            PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert);
            stmtInsert.setString(1, alias);
            stmtInsert.setString(2, clave);
            stmtInsert.setInt(3, idPersona);
            
            int resultado = stmtInsert.executeUpdate();
            stmtInsert.close();
            conn.close();
            
            return resultado > 0;
        } else {
            // Actualizar usuario existente
            String sqlUpdate = "UPDATE usuarios SET " +
                              "Alias = ?, " +
                              "Contrasenia = ? " +
                              "WHERE idUsuarios = ?";
            
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setString(1, alias);
            stmtUpdate.setString(2, clave);
            stmtUpdate.setInt(3, idUsuario);
            
            int filasAfectadas = stmtUpdate.executeUpdate();
            
            stmtUpdate.close();
            conn.close();
            
            return filasAfectadas > 0;
        }
    } catch (SQLException e) {
        vista.mostrarMensaje("Error al actualizar usuario: " + e.getMessage());
        return false;
    }
}


// MÉTODO PARA ELIMINAR (CON CASCADA)
public void eliminarUsuario() {
    // 1. Verificar que haya un ID de persona
    int idPersona = vista.getIdPersona();
    
    if (idPersona == 0) {
        vista.mostrarMensaje("No hay datos para eliminar. Primero busque un usuario.");
        return;
    }
    
    // 2. Obtener datos para mostrar en confirmación
    String nombre = vista.getTxtNombres();
    String cedula = vista.getTxtCedula();
    String alias = vista.getTxtAlias();
    
    // 3. Confirmación con advertencia
    String mensajeConfirmacion;
    if (!alias.isEmpty()) {
        mensajeConfirmacion = String.format(
            "️ **ELIMINACIÓN PERMANENTE** \n\n" +
            "¿Está SEGURO de eliminar?\n\n" +
            " Usuario: %s\n" +
            " Persona: %s\n" +
            " Cédula: %s\n\n" +
            " Esto eliminará:\n" +
            "   • El USUARIO '%s'\n" +
            "   • La PERSONA '%s'\n" +
            "   • Todos los datos relacionados\n\n" +
            " **¡ESTA ACCIÓN NO SE PUEDE DESHACER!**",
            alias, nombre, cedula, alias, nombre
        );
    } else {
        mensajeConfirmacion = String.format(
            "️ **ELIMINACIÓN PERMANENTE** ️\n\n" +
            "¿Está SEGURO de eliminar?\n\n" +
            "? Persona: %s\n" +
            "? Cédula: %s\n\n" +
            "? Esto eliminará la persona y cualquier usuario relacionado\n\n" +
            " **¡ESTA ACCIÓN NO SE PUEDE DESHACER!**",
            nombre, cedula
        );
    }
    
    
    Object[] opciones = {"✅ Sí, Eliminar", "❌ Cancelar"};
    int confirmacion = JOptionPane.showOptionDialog(
        vista,
        mensajeConfirmacion,
        "CONFIRMAR ELIMINACIÓN",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE,
        null,
        opciones,
        opciones[1] 
    );
    
    if (confirmacion != 0) { // 0 = Sí, Eliminar
        vista.mostrarMensaje("Eliminación cancelada.");
        return;
    }
    
    // 4. Ejecutar eliminación
    boolean eliminado = ejecutarEliminacion(idPersona);
    
    // 5. Mostrar resultado
    if (eliminado) {
        String mensajeExito = " **ELIMINACIÓN EXITOSA**\n\n";
        if (!alias.isEmpty()) {
            mensajeExito += "Usuario '" + alias + "' eliminado.\n";
        }
        mensajeExito += "Persona '" + nombre + "' eliminada.";
        
        vista.mostrarMensaje(mensajeExito);
        vista.limpiarCamposCompletos();
        
        // Mostrar en área de resultados
        vista.setCampoResultado("\n" + "=".repeat(40) + "\n" +
                               "ELIMINACIÓN EXITOSA\n" +
                               "=".repeat(40) + "\n" +
                               "Hora: " + new java.util.Date() + "\n" +
                               "Persona: " + nombre + "\n" +
                               "Cédula: " + cedula + "\n" +
                               (alias.isEmpty() ? "" : "Usuario: " + alias + "\n") +
                               "=".repeat(40));
    } else {
        vista.mostrarMensaje("❌ Error al eliminar. Verifique conexión a la base de datos.");
    }
}

// MÉTODO QUE EJECUTA LA ELIMINACIÓN EN LA BD
private boolean ejecutarEliminacion(int idPersona) {
    Connection conn = null;
    PreparedStatement stmt = null;
    
    try {
        // 1. Conectar
        ConexionBDD conexion = new ConexionBDD();
        conn = conexion.conectar();
        
        if (conn == null) {
            return false;
        }
        
        // 2. Preparar sentencia DELETE
        
        String sql = "DELETE FROM personas WHERE idPersonas = ?";
        stmt = conn.prepareStatement(sql);
        stmt.setInt(1, idPersona);
        
        // 3. Ejecutar
        int filasAfectadas = stmt.executeUpdate();
        
        // 4. Verificar resultado
        return filasAfectadas > 0;
        
    } catch (SQLException e) {
        // Manejar errores específicos
        String errorMsg = e.getMessage().toLowerCase();
        
        if (errorMsg.contains("foreign key constraint")) {
            vista.mostrarMensaje("❌ Error de integridad referencial.\n" +
                               "No se puede eliminar porque hay registros relacionados\n" +
                               "en otras tablas que no permiten eliminación en cascada.");
        } else if (errorMsg.contains("connection")) {
            vista.mostrarMensaje("❌ Error de conexión a la base de datos.");
        } else {
            vista.mostrarMensaje("❌ Error SQL: " + e.getMessage());
        }
        return false;
        
    } finally {
        
        try {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Error cerrando: " + e.getMessage());
        }
    }
}







    
    
     public void iniciar() {
        // 1. Asignar el Controlador como oyente a los botones de la Vista
        vista.getBtnGuardar().addActionListener(e -> generarUsuario());
        //pv.getBtnListar().addActionListener(e -> actualizarListaPersonas());
        vista.getBtnBuscar().addActionListener(e -> buscarUsuario()); 
        vista.getBtnLimpiar().addActionListener(e -> limpiarFormulario());
        vista.getBtnActualizar().addActionListener(e -> actualizarUsuario());
        vista.getBtnEliminar().addActionListener(e -> eliminarUsuario());
        // 2. Mostrar la Vista
        vista.setVisible(true);
        //actualizarListaPersonas(); // Carga inicial
    }
  
}
