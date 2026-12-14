package cl.duoc.atenas.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class Peticiones {
    private Peticiones() {
    }

    public record Login(
            @NotBlank(message = "Ingresa tu usuario") String usuario,
            @NotBlank(message = "Ingresa tu contraseña") String clave
    ) {
    }

    public record Registro(
            @NotBlank(message = "El usuario es obligatorio")
            @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres")
            @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Usa solo letras, números, punto o guion bajo")
            String usuario,

            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido")
            String correo,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
            String clave,

            @Size(max = 80, message = "La zona admite máximo 80 caracteres")
            String zona
    ) {
    }

    public record Recuperar(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido")
            String correo
    ) {
    }

    public record Restablecer(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido")
            String correo,

            @NotBlank(message = "El código es obligatorio")
            @Pattern(regexp = "^\\d{6}$", message = "El código tiene 6 dígitos")
            String codigo,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
            String nuevaClave
    ) {
    }

    public record Perfil(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido")
            String correo,

            @Size(max = 80, message = "La zona admite máximo 80 caracteres")
            String zona
    ) {
    }

    public record CambioRol(
            @NotBlank(message = "El rol es obligatorio") String rol
    ) {
    }
}
