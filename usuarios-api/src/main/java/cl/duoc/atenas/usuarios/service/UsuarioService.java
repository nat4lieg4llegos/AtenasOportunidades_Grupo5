package cl.duoc.atenas.usuarios.service;

import cl.duoc.atenas.usuarios.dto.Peticiones;
import cl.duoc.atenas.usuarios.dto.RecuperacionRespuesta;
import cl.duoc.atenas.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.atenas.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.atenas.usuarios.exception.ReglaNegocioException;
import cl.duoc.atenas.usuarios.model.Rol;
import cl.duoc.atenas.usuarios.model.Usuario;
import cl.duoc.atenas.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {
    private static final int MINUTOS_CODIGO = 15;

    private final UsuarioRepository repositorio;
    private final PasswordEncoder cifrador;
    private final SecureRandom azar = new SecureRandom();

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder cifrador) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
    }

    public Usuario iniciarSesion(Peticiones.Login datos) {
        Usuario u = repositorio.findByUsuarioIgnoreCase(datos.usuario().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!cifrador.matches(datos.clave(), u.getClaveCifrada())) {
            throw new CredencialesInvalidasException();
        }
        return u;
    }

    public Usuario registrar(Peticiones.Registro datos) {
        String usuario = datos.usuario().trim().toLowerCase();
        String correo = datos.correo().trim().toLowerCase();
        if (repositorio.existsByUsuarioIgnoreCase(usuario)) {
            throw new ReglaNegocioException("usuario", "Ese usuario ya existe");
        }
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("correo", "Ese correo ya está registrado");
        }
        Usuario u = new Usuario();
        u.setUsuario(usuario);
        u.setNombre(datos.nombre().trim());
        u.setCorreo(correo);
        u.setClaveCifrada(cifrador.encode(datos.clave()));
        u.setRol(Rol.MARKETING);
        u.setZona(datos.zona() == null ? "" : datos.zona().trim());
        return repositorio.save(u);
    }

    public RecuperacionRespuesta solicitarRecuperacion(Peticiones.Recuperar datos) {
        Usuario u = repositorio.findByCorreoIgnoreCase(datos.correo().trim())
                .orElseThrow(() -> new ReglaNegocioException("correo", "No hay una cuenta con ese correo"));
        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        u.setCodigoRecuperacion(codigo);
        u.setCodigoExpira(LocalDateTime.now().plusMinutes(MINUTOS_CODIGO));
        repositorio.save(u);
        return new RecuperacionRespuesta(
                "Código generado. En producción se enviaría al correo; vence en " + MINUTOS_CODIGO + " minutos.",
                codigo
        );
    }

    public void restablecer(Peticiones.Restablecer datos) {
        Usuario u = repositorio.findByCorreoIgnoreCase(datos.correo().trim())
                .orElseThrow(() -> new ReglaNegocioException("correo", "No hay una cuenta con ese correo"));
        boolean codigoValido = datos.codigo().equals(u.getCodigoRecuperacion())
                && u.getCodigoExpira() != null
                && u.getCodigoExpira().isAfter(LocalDateTime.now());
        if (!codigoValido) {
            throw new ReglaNegocioException("codigo", "El código no es válido o ya venció");
        }
        u.setClaveCifrada(cifrador.encode(datos.nuevaClave()));
        u.setCodigoRecuperacion(null);
        u.setCodigoExpira(null);
        repositorio.save(u);
    }

    public List<Usuario> listar() {
        return repositorio.findAllByOrderByNombreAsc();
    }

    public Usuario obtener(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new RecursoNoEncontradoException(id));
    }

    public Usuario actualizarPerfil(Long id, Peticiones.Perfil datos) {
        Usuario u = obtener(id);
        String correo = datos.correo().trim().toLowerCase();
        repositorio.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("correo", "Ese correo ya está registrado");
                });
        u.setNombre(datos.nombre().trim());
        u.setCorreo(correo);
        u.setZona(datos.zona() == null ? "" : datos.zona().trim());
        return repositorio.save(u);
    }

    public Usuario cambiarRol(Long id, Peticiones.CambioRol datos) {
        Usuario u = obtener(id);
        Rol nuevo;
        try {
            nuevo = Rol.valueOf(datos.rol().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("rol", "El rol no existe");
        }
        if (u.getRol() == Rol.ADMINISTRADOR && nuevo != Rol.ADMINISTRADOR && esUltimoAdministrador()) {
            throw new ReglaNegocioException("rol", "Debe quedar al menos un administrador");
        }
        u.setRol(nuevo);
        return repositorio.save(u);
    }

    public void eliminar(Long id) {
        Usuario u = obtener(id);
        if (u.getRol() == Rol.ADMINISTRADOR && esUltimoAdministrador()) {
            throw new ReglaNegocioException("rol", "No se puede eliminar al único administrador");
        }
        repositorio.delete(u);
    }

    private boolean esUltimoAdministrador() {
        return repositorio.countByRol(Rol.ADMINISTRADOR) <= 1;
    }
}
