package cl.duoc.atenas.usuarios.exception;

public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(Long id) {
        super("No existe el usuario con id " + id);
    }
}
