# usuarios-api

Microservicio de usuarios, roles y autenticación de **Atenas Oportunidades**. Spring Boot 3, JPA y H2 en archivo (`./data/usuariosdb`). Corre en `http://localhost:8081`; desde el emulador se llega con `http://10.0.2.2:8081`.

Las contraseñas se guardan cifradas con BCrypt. La API nunca devuelve la contraseña.

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/auth/login` | Inicia sesión (401 si las credenciales no coinciden) |
| POST | `/api/auth/registro` | Crea una cuenta nueva con el rol Equipo de marketing |
| POST | `/api/auth/recuperar` | Genera un código de 6 dígitos que vence en 15 minutos |
| POST | `/api/auth/restablecer` | Cambia la contraseña con el código |
| GET | `/api/usuarios` | Lista los usuarios |
| GET | `/api/usuarios/{id}` | Trae un usuario |
| PUT | `/api/usuarios/{id}` | Modifica el perfil (nombre, correo, zona) |
| PUT | `/api/usuarios/{id}/rol` | Cambia el rol (ADMINISTRADOR, SUPERVISOR, EJECUTIVO, MARKETING) |
| DELETE | `/api/usuarios/{id}` | Elimina la cuenta |

Al partir crea 4 cuentas de prueba, todas con la contraseña `Atenas2026`: `admin`, `supervisor`, `ejecutivo` y `marketing`.

Como es un proyecto académico sin servidor de correo, el código de recuperación se devuelve en la respuesta para poder probar el flujo completo.

## Ejecutar

Abrir esta carpeta en IntelliJ IDEA y ejecutar `UsuariosApiApplication`. Las pruebas (`UsuariosControllerTest`, MockMvc) se ejecutan con clic derecho en `src/test/java` → Run.
