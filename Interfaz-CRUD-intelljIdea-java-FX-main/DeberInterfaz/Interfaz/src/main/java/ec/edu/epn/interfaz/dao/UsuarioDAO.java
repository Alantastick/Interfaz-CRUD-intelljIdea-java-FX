package ec.edu.epn.interfaz.dao;

import ec.edu.epn.interfaz.excepciones.CredencialesInvalidasException;
import ec.edu.epn.interfaz.modelo.Usuario;
import ec.edu.epn.interfaz.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public Usuario login(String usuario, String clave)throws SQLException, CredencialesInvalidasException {

        String sql = "SELECT * FROM usuarios WHERE usuario =? AND clave =?";

        Connection con = Conexion.conectar();

        try{

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, usuario);

            ps.setString(2, clave);

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                return new Usuario(rs.getInt("id"), rs.getString("usuario"),
                            rs.getString("clave"), rs.getString("nombre"));
            }
            //return null;
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }finally {
            con.close();
        }
    }
}
