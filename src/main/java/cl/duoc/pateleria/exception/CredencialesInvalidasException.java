package cl.duoc.pateleria.exception;

// El manejador global la convierte en una respuesta HTTP 401.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}