package cl.duoc.atenas.usuarios.controller;

import cl.duoc.atenas.usuarios.dto.Peticiones;
import cl.duoc.atenas.usuarios.dto.RecuperacionRespuesta;
import cl.duoc.atenas.usuarios.dto.UsuarioRespuesta;
import cl.duoc.atenas.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UsuarioService servicio;

    public AuthController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/login")
    public UsuarioRespuesta login(@Valid @RequestBody Peticiones.Login datos) {
        return UsuarioRespuesta.desde(servicio.iniciarSesion(datos));
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioRespuesta> registro(@Valid @RequestBody Peticiones.Registro datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioRespuesta.desde(servicio.registrar(datos)));
    }

    @PostMapping("/recuperar")
    public RecuperacionRespuesta recuperar(@Valid @RequestBody Peticiones.Recuperar datos) {
        return servicio.solicitarRecuperacion(datos);
    }

    @PostMapping("/restablecer")
    public Map<String, String> restablecer(@Valid @RequestBody Peticiones.Restablecer datos) {
        servicio.restablecer(datos);
        return Map.of("mensaje", "Contraseña actualizada");
    }
}
