package ec.edu.epn.interfaz.controlador;

import ec.edu.epn.interfaz.HelloApplication;
import ec.edu.epn.interfaz.dao.UsuarioDAO;
import ec.edu.epn.interfaz.excepciones.CredencialesInvalidasException;
import ec.edu.epn.interfaz.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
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

            abrirVentanaCrudCliente(u);

        }catch (CredencialesInvalidasException e){
            lblMensaje.setText(e.getMessage());
        }catch (SQLException e){
            lblMensaje.setText("Error de conexion: " + e.getMessage());
        }catch(IOException e){
            lblMensaje.setText("No se pudo abrir la ventana de cliente" + e.getMessage());
        }
    }

    private void abrirVentanaCrudCliente(Usuario u)throws IOException{
        FXMLLoader looader = new FXMLLoader(HelloApplication.class.getResource("/clientes-view.fxml"));
        Stage stage = (Stage) txtUsuario.getScene().getWindow();

        stage.setScene(new Scene(looader.load()));

        stage.setTitle("Administracion de clientes - Bienvenido, " + u.getNombre());
    }

}
