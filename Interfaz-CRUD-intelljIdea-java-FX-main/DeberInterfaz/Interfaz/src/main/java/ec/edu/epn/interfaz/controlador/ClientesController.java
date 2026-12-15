package ec.edu.epn.interfaz.controlador;

import ec.edu.epn.interfaz.HelloApplication;
import ec.edu.epn.interfaz.dao.ClienteDAO;
import ec.edu.epn.interfaz.excepciones.DatosInvalidosException;
import ec.edu.epn.interfaz.modelo.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class ClientesController {

    @FXML
    private TableColumn<?, ?> colActivo;

    @FXML
    private TableColumn<?, ?> colApellidos;

    @FXML
    private TableColumn<?, ?> colCedula;

    @FXML
    private TableColumn<?, ?> colDireccion;

    @FXML
    private TableColumn<?, ?> colEmail;

    @FXML
    private TableColumn<?, ?> colFechaNac;

    @FXML
    private TableColumn<?, ?> colId;

    @FXML
    private TableColumn<?, ?> colNombres;

    @FXML
    private TableColumn<?, ?> colSexo;

    @FXML
    private TableColumn<?, ?> colSueldo;

    @FXML
    private TableView<Cliente> tabla;

    @FXML
    private TextField txtBuscar;

    private final ClienteDAO clienteDAO = new ClienteDAO();

    private void mostrarError(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void cargarTabla(){
        try{
            tabla.getItems().setAll(clienteDAO.buscar(txtBuscar.getText()));
        } catch (SQLException e) {
            mostrarError("Error de bade de datos: " + e.getMessage());
        }
    }

    public void initialize(){
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCedula.setCellValueFactory(new PropertyValueFactory<>("cedula"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colFechaNac.setCellValueFactory(new PropertyValueFactory<>("fechaNacimiento"));
        colSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colSueldo.setCellValueFactory(new PropertyValueFactory<>("sueldo"));
        colActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));
        cargarTabla();
    }

    private Cliente seleccionado(){
        Cliente c = tabla.getSelectionModel().getSelectedItem();
        if(c == null){
            throw new DatosInvalidosException("Seleccione un cliente de la tabla");
        }
        return c;
    }

    private void abrirFormulario(Cliente c)throws IOException{

        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/cliente-form-view.fxml"));
        Stage ventana = new Stage();
        ventana.setScene(new Scene(loader.load()));
        ClienteFormController formulario = loader.getController();
        formulario.setCliente(c);
        ventana.setTitle(c == null ? "Nuevo cliente" : "Actualizar cliente");
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();
        cargarTabla();
    }


    @FXML
    void colId(ActionEvent event) {

    }

    @FXML
    void onActualizarClick(ActionEvent event) {
        try {
            abrirFormulario(seleccionado());
        }catch (DatosInvalidosException e){
            mostrarError(e.getMessage());
        }catch (IOException e){
            mostrarError("No se puede abrir el formulario");
        }

    }

    @FXML
    void onBuscarClick(ActionEvent event) {
        cargarTabla();

    }

    @FXML
    void onEliminarClick(ActionEvent event) {
        try{
            Cliente c = seleccionado();

            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
            alerta.setContentText("¿Eliminar a " + c.getNombres() + "?");
            if(alerta.showAndWait().get() == ButtonType.OK){
                clienteDAO.eliminar(c.getId());

                cargarTabla();
            }
        }catch (DatosInvalidosException e){
            mostrarError(e.getMessage());
        }catch (SQLException e){
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    void onNuevoClick(ActionEvent event) {
        try {
            abrirFormulario(null);
        }catch (IOException e){
            mostrarError("No se puede abrir el formulario");
        }
    }



}
