package cl.duoc.atenas.usuarios.dto;

import cl.duoc.atenas.usuarios.model.Usuario;

public record UsuarioRespuesta(Long id, String usuario, String nombre, String correo, String rol, String perfil, String zona) {
    public static UsuarioRespuesta desde(Usuario u) {
        return new UsuarioRespuesta(
                u.getId(), u.getUsuario(), u.getNombre(), u.getCorreo(),
                u.getRol().name(), u.getRol().getEtiqueta(), u.getZona() == null ? "" : u.getZona()
        );
    }
}
