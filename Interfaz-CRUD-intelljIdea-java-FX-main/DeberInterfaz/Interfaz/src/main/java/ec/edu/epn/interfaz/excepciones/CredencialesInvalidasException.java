package ec.edu.epn.interfaz.excepciones;

public class CredencialesInvalidasException extends Exception{
    public CredencialesInvalidasException(String mensaje){
        super(mensaje);
    }
}
