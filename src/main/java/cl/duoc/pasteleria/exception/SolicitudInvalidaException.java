package cl.duoc.pasteleria.exception;

// El manejador global la convierte en una respuesta HTTP 400.
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}