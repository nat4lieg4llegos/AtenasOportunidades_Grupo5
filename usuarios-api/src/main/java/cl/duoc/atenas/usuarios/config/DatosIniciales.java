package cl.duoc.atenas.usuarios.config;

import cl.duoc.atenas.usuarios.model.Rol;
import cl.duoc.atenas.usuarios.model.Usuario;
import cl.duoc.atenas.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {
    static final String CLAVE_DEMO = "Atenas2026";

    private final UsuarioRepository repositorio;
    private final PasswordEncoder cifrador;

    public DatosIniciales(UsuarioRepository repositorio, PasswordEncoder cifrador) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("admin", "Administración Demo", "admin.demo@ejemplo.cl", Rol.ADMINISTRADOR, "Región Metropolitana");
        crearSiNoExiste("supervisor", "Supervisor Demo", "supervisor.demo@ejemplo.cl", Rol.SUPERVISOR, "Región Metropolitana");
        crearSiNoExiste("ejecutivo", "Ejecutiva Demo", "ejecutiva.demo@ejemplo.cl", Rol.EJECUTIVO, "Santiago Sur");
        crearSiNoExiste("marketing", "Marketing Demo", "marketing.demo@ejemplo.cl", Rol.MARKETING, "Región Metropolitana");
    }

    private void crearSiNoExiste(String usuario, String nombre, String correo, Rol rol, String zona) {
        if (repositorio.existsByUsuarioIgnoreCase(usuario)) {
            return;
        }
        Usuario u = new Usuario();
        u.setUsuario(usuario);
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setClaveCifrada(cifrador.encode(CLAVE_DEMO));
        u.setRol(rol);
        u.setZona(zona);
        repositorio.save(u);
    }
}
