package ec.edu.epn.interfaz.dao;

import com.mysql.cj.exceptions.ClosedOnExpiredPasswordException;
import ec.edu.epn.interfaz.excepciones.DatosInvalidosException;
import ec.edu.epn.interfaz.modelo.Cliente;
import ec.edu.epn.interfaz.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Define la clase DAO (Data Access Object) encargada de manejar las operaciones de base de datos para la entidad Cliente
public class ClienteDAO {

    // Método privado para validar que los campos obligatorios de un Cliente no estén vacíos o nulos
    private void validar(Cliente c){
        // Comprueba si cédula, nombres, apellidos, dirección o email están en blanco, o si la fecha de nacimiento es nula
        if(c.getCedula().isBlank() || c.getNombres().isBlank() || c.getApellidos().isBlank()
                || c.getDireccion().isBlank() || c.getEmail().isBlank() || c.getFechaNacimiento() == null){
            // Si algún campo falla la validación, lanza una excepción personalizada deteniendo la ejecución
            throw new DatosInvalidosException("Complete todos los campos");
        }
    }

    // Método público que busca clientes cuya cédula coincida parcial o totalmente con el texto recibido; puede lanzar SQLException
    public List<Cliente>buscar(String cedula) throws SQLException{
        // Crea una lista vacía donde se guardarán los clientes encontrados
        List<Cliente>lista = new ArrayList<>();
        // Define la consulta SQL parametrizada usando LIKE para búsquedas parciales
        String sql = "SELECT * FROM clientes WHERE cedula LIKE ?";
        // Abre una conexión con la base de datos usando tu clase Conexion
        Connection con = Conexion.conectar();
        // Bloque try-finally para asegurar que la conexión se cierre pase lo que pase
        try {
            // Prepara la sentencia SQL para evitar inyección SQL y asignar parámetros
            PreparedStatement ps = con.prepareStatement(sql);
            // Reemplaza el primer signo '?' con la cédula rodeada de '%' (busca coincidencias en cualquier parte del texto)
            ps.setString(1, "%"+cedula+"%");
            // Ejecuta la consulta SELECT y guarda los resultados obtenidos en un ResultSet
            ResultSet rs = ps.executeQuery();
            // Recorre fila por fila los resultados devueltos por la base de datos
            while(rs.next()){
                // Convierte la fila actual en un objeto Cliente y lo agrega a la lista
                lista.add(crearCliente(rs));
            }
        }finally {
            // Cierra la conexión con la base de datos para liberar recursos
            con.close();
        }
        // Devuelve la lista con todos los clientes encontrados (estará vacía si no hubo coincidencias)
        return lista;
    }

    // Método público para insertar un nuevo registro de cliente en la base de datos
    public void insertar(Cliente c)throws SQLException{
        // Llama al método validar() antes de intentar guardar; si algo falta, detiene el método aquí
        validar(c);
        // Define la consulta SQL INSERT con 9 signos '?' que representan los valores a insertar
        String sql = "INSERT INTO clientes(cedula, nombres, apellidos, fecha_nacimiento, sexo, direccion, email, sueldo, activo)" +
                "VALUES(?,?,?,?,?,?,?,?,?))";
        // Abre la conexión a la base de datos
        Connection con = Conexion.conectar();
        try {
            // Prepara la consulta SQL
            PreparedStatement ps = con.prepareStatement(sql);
            // Llama al método auxiliar para rellenar los 9 signos '?' con los datos del objeto Cliente
            asignarDatos(ps,c);
            // Ejecuta la inserción en la base de datos (executeUpdate se usa para INSERT, UPDATE y DELETE)
            ps.executeUpdate();
        }finally {
            // Cierra la conexión con la base de datos
            con.close();
        }
    }

    // Método auxiliar privado que asigna los atributos del Cliente a los primeros 9 parámetros de un PreparedStatement
    private void asignarDatos(PreparedStatement ps, Cliente c)throws SQLException{
        // Asigna la cédula al parámetro 1 (String)
        ps.setString(1, c.getCedula());
        // Asigna los nombres al parámetro 2 (String)
        ps.setString(2, c.getNombres());
        // Asigna los apellidos al parámetro 3 (String)
        ps.setString(3, c.getApellidos());
        // Asigna la fecha de nacimiento al parámetro 4 (usando setObject para compatibilidad con LocalDate)
        ps.setObject(4, c.getFechaNacimiento());
        // Convierte el char de sexo a String y lo asigna al parámetro 5
        ps.setString(5, String.valueOf(c.getSexo()));
        // Asigna la dirección al parámetro 6 (String)
        ps.setString(6,c.getDireccion());
        // Asigna el correo electrónico al parámetro 7 (String)
        ps.setString(7,c.getEmail());
        // Asigna el sueldo al parámetro 8 (double)
        ps.setDouble(8,c.getSueldo());
        // Asigna el estado activo/inactivo al parámetro 9 (boolean)
        ps.setBoolean(9,c.isActivo());
    }

    // Método público para actualizar los datos de un cliente existente buscando por su ID
    public void actualizar(Cliente c)throws SQLException{
        // Valida que los campos obligatorios del cliente no estén vacíos
        validar(c);
        // Define la consulta SQL UPDATE con 9 campos a modificar y 1 condición WHERE (total: 10 parámetros '?')
        String sql = "UPDATE clientes SET cedula = ?, nombres = ?, apellidos =?, fecha_nacimiento =?, sexo =?" +
                "direccion =?, email =?, sueldo =?, activo =? WHERE id =?";
        // Abre la conexión a la base de datos
        Connection con = Conexion.conectar();
        try {
            // Prepara la sentencia SQL
            PreparedStatement ps = con.prepareStatement(sql);
            // Rellena los primeros 9 signos '?' con los datos actualizados del cliente
            asignarDatos(ps, c);
            // Asigna el ID del cliente para la cláusula WHERE
            ps.setInt(1,c.getId());
            // Ejecuta la actualización en la base de datos
            ps.executeUpdate();
        }finally {
            // Cierra la conexión con la base de datos
            con.close();
        }
    }

    // Método público para eliminar un cliente de la base de datos usando su ID
    public void eliminar(Cliente c)throws SQLException{
        // Define la consulta SQL DELETE filtrando por el ID del cliente
        String sql = "DELETE FROM clientes WHERE id = ?";
        // Abre la conexión a la base de datos
        Connection con = Conexion.conectar();
        try {
            // Prepara la sentencia SQL
            PreparedStatement ps = con.prepareStatement(sql);
            // Reemplaza el signo '?' con el ID del cliente a eliminar
            ps.setInt(1,c.getId());
            // Ejecuta el borrado en la base de datos
            ps.executeUpdate();
        }finally {
            // Cierra la conexión con la base de datos
            con.close();
        }
    }

    // Método auxiliar privado que transforma una fila de resultados (ResultSet) en un objeto Java de tipo Cliente
    private Cliente crearCliente(ResultSet rs)throws SQLException{
        // Instancia y devuelve un nuevo objeto Cliente extrayendo cada columna por su nombre en la tabla
        return new Cliente(
                rs.getInt("id"),                                     // Extrae el entero de la columna "id"
                rs.getString("cedula"),                              // Extrae el texto de la columna "cedula"
                rs.getString("nombres"),                             // Extrae el texto de la columna "nombres"
                rs.getString("apellidos"),                           // Extrae el texto de la columna "apellidos"
                rs.getObject("fecha_nacimiento", LocalDate.class),   // Extrae la fecha y la convierte a LocalDate
                rs.getString("sexo").charAt(0),                      // Extrae el texto de "sexo" y toma su primer carácter (char)
                rs.getString("direccion"),                           // Extrae el texto de la columna "direccion"
                rs.getString("email"),                               // Extrae el texto de la columna "email"
                rs.getDouble("sueldo"),                              // Extrae el decimal de la columna "sueldo"
                rs.getBoolean("activo")                              // Extrae el booleano de la columna "activo"
        );
    }
}