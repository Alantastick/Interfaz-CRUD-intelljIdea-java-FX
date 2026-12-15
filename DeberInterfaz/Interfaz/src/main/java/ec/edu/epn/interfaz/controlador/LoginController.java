package ec.edu.epn.interfaz.controlador;

import ec.edu.epn.interfaz.dao.UsuarioDAO;
import ec.edu.epn.interfaz.excepciones.CredencialesInvalidasException;
import ec.edu.epn.interfaz.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController {

    @FXML
    private Button btnIngresar;

    @FXML
    private Label lblMensaje;

    @FXML
    private PasswordField txtClave;

    @FXML
    private TextField txtUsuario;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    void onIngresarClick(ActionEvent event) {
        try {
            Usuario u = usuarioDAO.login(txtUsuario.getText(), txtClave.getText());

            lblMensaje.setText("Bienvenido, " + u.getNombre());

        }catch (CredencialesInvalidasException e){
            lblMensaje.setText(e.getMessage());
        }catch (SQLException e){
            lblMensaje.setText("Error de conexion: " + e.getMessage());
        }
    }

}
