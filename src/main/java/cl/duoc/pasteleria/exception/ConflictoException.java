package cl.duoc.pasteleria.exception;

// El manejador global la convierte en una respuesta HTTP 409.
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}