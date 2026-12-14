package cl.duoc.atenas.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:pruebasusuarios;DB_CLOSE_DELAY=-1")
class UsuariosControllerTest {
    @Autowired
    private MockMvc mvc;

    private ResultActions postJson(String ruta, String json) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions putJson(String ruta, String json) throws Exception {
        return mvc.perform(put(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String valor(String json, String campo) {
        return json.replaceAll(".*\"" + campo + "\":\"?([^\",}]*)\"?.*", "$1");
    }

    private String registrarNuevo() throws Exception {
        String nombre = "prueba" + UUID.randomUUID().toString().substring(0, 8);
        String cuerpo = postJson("/api/auth/registro", """
                {"usuario":"%s","nombre":"Persona de Prueba","correo":"%s@ejemplo.cl","clave":"ClaveSegura1","zona":"Puente Alto"}
                """.formatted(nombre, nombre))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return cuerpo;
    }

    @Test
    void loginCorrecto_devuelveElUsuarioSinLaClave() throws Exception {
        postJson("/api/auth/login", "{\"usuario\":\"admin\",\"clave\":\"Atenas2026\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
                .andExpect(jsonPath("$.perfil").value("Administrador"))
                .andExpect(jsonPath("$.claveCifrada").doesNotExist());
    }

    @Test
    void loginIncorrecto_devuelve401() throws Exception {
        postJson("/api/auth/login", "{\"usuario\":\"admin\",\"clave\":\"OtraClave99\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void registro_creaLaCuentaConElRolMinimo() throws Exception {
        String cuerpo = registrarNuevo();
        String usuario = valor(cuerpo, "usuario");

        postJson("/api/auth/login", "{\"usuario\":\"%s\",\"clave\":\"ClaveSegura1\"}".formatted(usuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("MARKETING"));
    }

    @Test
    void registroDuplicado_devuelveErrorEnElCampoUsuario() throws Exception {
        postJson("/api/auth/registro", """
                {"usuario":"admin","nombre":"Otra Persona","correo":"otra.persona@ejemplo.cl","clave":"ClaveSegura1"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuario").value("Ese usuario ya existe"));
    }

    @Test
    void registroConDatosInvalidos_devuelveUnErrorPorCampo() throws Exception {
        postJson("/api/auth/registro", """
                {"usuario":"ab","nombre":"","correo":"no-es-correo","clave":"123"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuario").exists())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.clave").exists());
    }

    @Test
    void recuperarYRestablecer_permiteEntrarConLaClaveNueva() throws Exception {
        String cuenta = registrarNuevo();
        String correo = valor(cuenta, "correo");
        String usuario = valor(cuenta, "usuario");

        String respuesta = postJson("/api/auth/recuperar", "{\"correo\":\"%s\"}".formatted(correo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String codigo = valor(respuesta, "codigo");

        postJson("/api/auth/restablecer", """
                {"correo":"%s","codigo":"%s","nuevaClave":"NuevaClave22"}
                """.formatted(correo, codigo))
                .andExpect(status().isOk());

        postJson("/api/auth/login", "{\"usuario\":\"%s\",\"clave\":\"NuevaClave22\"}".formatted(usuario))
                .andExpect(status().isOk());
    }

    @Test
    void codigoIncorrecto_noCambiaLaClave() throws Exception {
        String correo = valor(registrarNuevo(), "correo");
        postJson("/api/auth/recuperar", "{\"correo\":\"%s\"}".formatted(correo)).andExpect(status().isOk());

        postJson("/api/auth/restablecer", """
                {"correo":"%s","codigo":"000000","nuevaClave":"NuevaClave22"}
                """.formatted(correo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists());
    }

    @Test
    void actualizarPerfil_cambiaNombreYZona() throws Exception {
        String id = valor(registrarNuevo(), "id");

        putJson("/api/usuarios/" + id, """
                {"nombre":"Nombre Editado","correo":"editado.%s@ejemplo.cl","zona":"Valparaíso"}
                """.formatted(id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nombre Editado"))
                .andExpect(jsonPath("$.zona").value("Valparaíso"));
    }

    @Test
    void cambiarRol_actualizaLosPrivilegios() throws Exception {
        String id = valor(registrarNuevo(), "id");

        putJson("/api/usuarios/" + id + "/rol", "{\"rol\":\"SUPERVISOR\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("SUPERVISOR"))
                .andExpect(jsonPath("$.perfil").value("Supervisor comercial"));
    }

    @Test
    void noSePuedeQuitarElRolAlUnicoAdministrador() throws Exception {
        String admin = postJson("/api/auth/login", "{\"usuario\":\"admin\",\"clave\":\"Atenas2026\"}")
                .andReturn().getResponse().getContentAsString();

        putJson("/api/usuarios/" + valor(admin, "id") + "/rol", "{\"rol\":\"MARKETING\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rol").value("Debe quedar al menos un administrador"));
    }

    @Test
    void eliminar_borraLaCuenta() throws Exception {
        String id = valor(registrarNuevo(), "id");

        mvc.perform(delete("/api/usuarios/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/" + id)).andExpect(status().isNotFound());
    }
}
