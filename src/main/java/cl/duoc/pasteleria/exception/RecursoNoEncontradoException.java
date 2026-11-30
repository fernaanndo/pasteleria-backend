package cl.duoc.pasteleria.exception;

// El manejador global la convierte en una respuesta HTTP 404.
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}