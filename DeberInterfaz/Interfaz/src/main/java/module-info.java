module ec.edu.epn.interfaz {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires mysql.connector.j;


    opens ec.edu.epn.interfaz to javafx.fxml;
    opens ec.edu.epn.interfaz.controlador to javafx.fxml;
    opens ec.edu.epn.interfaz.modelo to javafx.base;
    exports ec.edu.epn.interfaz;
}