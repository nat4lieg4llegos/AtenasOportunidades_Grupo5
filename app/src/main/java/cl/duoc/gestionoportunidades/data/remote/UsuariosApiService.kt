package cl.duoc.gestionoportunidades.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuariosApiService {
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginPeticion): UsuarioDto

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroPeticion): UsuarioDto

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarPeticion): RecuperacionDto

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerPeticion): Map<String, String>

    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilPeticion): UsuarioDto

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body datos: RolPeticion): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
