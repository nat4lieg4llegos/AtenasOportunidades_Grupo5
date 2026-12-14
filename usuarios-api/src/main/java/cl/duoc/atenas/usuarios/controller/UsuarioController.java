package cl.duoc.atenas.usuarios.controller;

import cl.duoc.atenas.usuarios.dto.Peticiones;
import cl.duoc.atenas.usuarios.dto.UsuarioRespuesta;
import cl.duoc.atenas.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<UsuarioRespuesta> listar() {
        return servicio.listar().stream().map(UsuarioRespuesta::desde).toList();
    }

    @GetMapping("/{id}")
    public UsuarioRespuesta obtener(@PathVariable("id") Long id) {
        return UsuarioRespuesta.desde(servicio.obtener(id));
    }

    @PutMapping("/{id}")
    public UsuarioRespuesta actualizarPerfil(@PathVariable("id") Long id, @Valid @RequestBody Peticiones.Perfil datos) {
        return UsuarioRespuesta.desde(servicio.actualizarPerfil(id, datos));
    }

    @PutMapping("/{id}/rol")
    public UsuarioRespuesta cambiarRol(@PathVariable("id") Long id, @Valid @RequestBody Peticiones.CambioRol datos) {
        return UsuarioRespuesta.desde(servicio.cambiarRol(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
