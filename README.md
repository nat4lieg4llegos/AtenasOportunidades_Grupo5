# Atenas Oportunidades

App Android para gestionar oportunidades y activaciones corporativas, con dos microservicios propios (oportunidades y usuarios) y conexión a una API externa de feriados. La hicimos para **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC), a partir del caso semestral de **Agencia Atenas**, una agencia de marketing directo que necesita encontrar a tiempo eventos corporativos, ferias y actividades municipales donde ofrecer sus convenios, y llevar el seguimiento de cada gestión en un solo lugar.

> Todos los datos de la app son **ficticios**. No usamos nombres, correos, teléfonos, RUT ni credenciales reales.

**Versión:** 5.0-EFT · **Sección:** DSY1105-003D · **Equipo:** 5 · **Sede:** Puente Alto

## Integrantes
| Nombre | Rol en el proyecto |
|---|---|
| Natalie Gallegos Andulce | Desarrollo app móvil y microservicio |
| Pamela Cocq | Desarrollo app móvil y microservicio |

## El problema
Hoy el equipo comercial busca oportunidades a mano en redes sociales y sitios web, y la información termina repartida entre correos, mensajes y notas personales. Las oportunidades se detectan tarde y nadie sabe bien qué se contactó, qué propuesta se envió o qué gestión está atrasada. La app junta todo eso: registro, prioridad y seguimiento de cada oportunidad.

## Funcionalidades
- **Cuentas de usuario completas**: inicio de sesión, registro, recuperación de contraseña con código y modificación del perfil, todo contra el microservicio `usuarios-api`. La sesión se mantiene al reabrir la app.
- **Cuatro roles con privilegios distintos** (Administrador, Supervisor comercial, Ejecutivo comercial y Equipo de marketing). El administrador gestiona usuarios y cambia roles desde la app. Ver la tabla de perfiles más abajo.
- **Panel de inicio** con indicadores animados (total, eventos próximos, seguimientos atrasados y confirmadas) y alertas de gestión.
- **Registro y edición de oportunidades** con todos los datos del caso: evento, organización, tipo, fuente, fechas, horario, comuna, región, público, prioridad, potencial, estado, responsable, contacto, condiciones, costo y observaciones.
- **Validación por campo** con ícono, mensaje específico y reglas de negocio (por ejemplo, rechaza el 31/02 y "Propuesta enviada" exige un contacto registrado).
- **Búsqueda y filtros** por texto, estado, prioridad, tipo, región y eventos próximos, con tres órdenes.
- **Ficha de la oportunidad** con cambio de estado, edición, eliminación con confirmación e historial de gestión.
- **Acciones de seguimiento** (los 12 tipos del caso) con próxima acción y fecha.
- **Persistencia local con SQLite**: dos tablas relacionadas (oportunidades y seguimientos), así que los datos no se pierden al cerrar la app.
- **Sincronización con nuestro microservicio** `atenas-api` (Spring Boot) usando Retrofit.
- **Feriados en Chile (API externa)**: pantalla que consulta la API pública Nager.Date, muestra el próximo feriado y la lista del año, y permite cambiar de año. Si no hay internet, avisa y ofrece reintentar. Sirve para planificar las activaciones evitando los feriados.
- **Recursos nativos**: ubicación (completa comuna y región), cámara (foto del afiche o stand) y notificaciones (recordatorio de seguimiento).

## Endpoints

### Microservicio propio: `atenas-api`
Spring Boot + JPA + H2. Corre en `http://localhost:8080`; desde el emulador se llega con `http://10.0.2.2:8080`.

| Método | Endpoint | Qué hace |
|---|---|---|
| GET | `/api/oportunidades` | Lista todas las oportunidades |
| GET | `/api/oportunidades/{id}` | Trae una oportunidad (404 si no existe) |
| POST | `/api/oportunidades` | Crea una oportunidad (400 con el detalle si hay datos inválidos) |
| PUT | `/api/oportunidades/{id}` | Actualiza una oportunidad |
| DELETE | `/api/oportunidades/{id}` | Elimina una oportunidad |

La app trabaja *offline first*: cada cambio se guarda primero en SQLite y después se sincroniza. Si el servidor está apagado, la app sigue funcionando, muestra "Sin conexión con el servidor" y manda los cambios pendientes en la siguiente sincronización.

![Respuesta JSON del microservicio y la app sincronizada](docs/capturas/microservicio-json.png)

### Microservicio propio: `usuarios-api`
Spring Boot + JPA + H2, con contraseñas cifradas con BCrypt. Corre en `http://localhost:8081`; desde el emulador se llega con `http://10.0.2.2:8081`.

| Método | Endpoint | Qué hace |
|---|---|---|
| POST | `/api/auth/login` | Inicia sesión (401 si no coinciden usuario y contraseña) |
| POST | `/api/auth/registro` | Crea una cuenta; parte con el rol Equipo de marketing |
| POST | `/api/auth/recuperar` | Genera un código de 6 dígitos que vence en 15 minutos |
| POST | `/api/auth/restablecer` | Cambia la contraseña con el código |
| GET | `/api/usuarios` | Lista los usuarios |
| GET | `/api/usuarios/{id}` | Trae un usuario |
| PUT | `/api/usuarios/{id}` | Modifica el perfil (nombre, correo, zona) |
| PUT | `/api/usuarios/{id}/rol` | Cambia el rol (no deja quitar al último administrador) |
| DELETE | `/api/usuarios/{id}` | Elimina la cuenta |

Al partir crea las 4 cuentas de prueba. Como es un proyecto académico sin servidor de correo, el código de recuperación vuelve en la respuesta y la app lo muestra como "código de prueba".

Si este servidor está apagado, el inicio de sesión sigue funcionando con las 4 cuentas de prueba guardadas en la app (modo sin conexión). Registro, recuperación, perfil y gestión de usuarios sí necesitan el servidor y lo avisan en pantalla.

### API externa: Nager.Date (feriados)
| Método | Endpoint | Qué hace |
|---|---|---|
| GET | `https://date.nager.at/api/v3/PublicHolidays/{anio}/CL` | Feriados de Chile para el año indicado |

Ejemplo: `https://date.nager.at/api/v3/PublicHolidays/2026/CL`. No necesita clave. De la respuesta usamos `date`, `localName` y `global` (si el feriado es nacional o regional).

![Pantalla de feriados consumiendo la API externa](docs/capturas/api-externa-feriados.png)

| Archivo | Para qué está |
|---|---|
| `data/remote/OportunidadApiService.kt` | Endpoints del microservicio de oportunidades (Retrofit) |
| `data/remote/UsuariosApiService.kt` | Endpoints del microservicio de usuarios (Retrofit) |
| `data/remote/FeriadosApiService.kt` | Endpoint de la API de feriados (Retrofit) |
| `data/remote/RetrofitInstance.kt` | Las tres instancias de Retrofit (oportunidades, usuarios y Nager.Date) |
| `repository/AuthRepository.kt` | Login, registro, recuperación, perfil y gestión de usuarios contra `usuarios-api` |
| `repository/OportunidadRepository.kt` | Une SQLite con el microservicio y maneja la sincronización |
| `repository/FeriadoRepository.kt` | Convierte la respuesta de feriados y calcula el próximo |
| `atenas-api/` y `usuarios-api/` | Código de los dos microservicios (cada uno tiene su README) |

## Almacenamiento local y externo
| | Local (en el teléfono) | Externo (microservicios) |
|---|---|---|
| Tecnología | SQLite (`AtenasDbHelper` + DAOs) y SharedPreferences (`SesionManager`) | H2 con JPA en `atenas-api` y `usuarios-api` |
| Qué guarda | Oportunidades y seguimientos para trabajar sin conexión, más la sesión abierta | La copia compartida de las oportunidades y las cuentas de usuario |
| Por qué | El equipo comercial trabaja en terreno con señal inestable: la app no puede depender de la red para registrar | Los datos tienen que estar en un lugar común para todo el equipo, y las contraseñas no deben quedar en el teléfono |

Las oportunidades se guardan primero en SQLite y después se sincronizan con `atenas-api`. Las cuentas viven solo en `usuarios-api`; el teléfono guarda únicamente la sesión, nunca la contraseña.

## Cómo ejecutar el proyecto

### 1. Levantar los microservicios (IntelliJ IDEA)
1. Abrir la carpeta `atenas-api` con **File → Open**, esperar a que Maven descargue las dependencias y ejecutar `AtenasApiApplication` con ▶.
2. Abrir la carpeta `usuarios-api` con **File → Open → New Window** y ejecutar `UsuariosApiApplication` con ▶.
3. Para comprobar que funcionan, abrir en el navegador `http://localhost:8080/api/oportunidades` y `http://localhost:8081/api/usuarios`.

Si los servidores no están levantados, la app funciona igual: no sincroniza y entra con las cuentas de prueba.

### 2. Ejecutar la app (Android Studio)
1. Abrir la carpeta del proyecto (la que tiene `settings.gradle.kts`) con **File → Open**.
2. Esperar a que termine **Gradle Sync** (la primera vez necesita internet).
3. Elegir un emulador con API 26 o superior (recomendado API 33+).
4. Presionar **Run ▶**.
5. Entrar con una de las cuentas de prueba (todas con la contraseña `Atenas2026`): `admin`, `supervisor`, `ejecutivo` o `marketing`. También se puede crear una cuenta nueva con **Crear cuenta**.
6. Para ver la API externa: en el inicio, botón **Feriados en Chile (API externa)**. El emulador necesita internet.

La primera vez se cargan 3 oportunidades de ejemplo con fechas relativas a hoy, para que se vean las alertas.

### 3. Instalar el APK firmado
El APK ya generado está en `apk/AtenasOportunidades_Grupo5.apk`.
1. Si en el emulador está instalada la versión de desarrollo, desinstalarla primero (la firma es distinta y Android no deja reemplazarla).
2. Arrastrar el archivo `.apk` sobre la ventana del emulador, o en un teléfono abrirlo y aceptar "instalar apps de origen desconocido".

### Probar los recursos nativos en el emulador
- **Ubicación:** *Extended controls (···) → Location*, marcar un punto (por ejemplo, Puente Alto) y *Set location*. Luego en el formulario, "Completar comuna con mi ubicación".
- **Cámara:** el emulador muestra una escena virtual; se toma la foto y se confirma.
- **Notificaciones:** en una ficha, "Probar notificación (10 s)", aceptar el permiso y esperar.

## Perfiles y permisos
| Perfil | Usuario de prueba | Crear y editar | Cambiar estado | Eliminar | Seguimientos | Gestionar usuarios |
|---|---|---|---|---|---|---|
| Administrador | `admin` | Sí | Sí | Sí | Sí | Sí |
| Supervisor comercial | `supervisor` | Sí | Sí | Sí | Sí | No |
| Ejecutivo comercial | `ejecutivo` | Sí | Sí | No | Sí | No |
| Equipo de marketing | `marketing` | No | No | No | Sí | No |

Los permisos están en `data/model/Perfil.kt`. La pantalla oculta lo que el perfil no puede usar, y el ViewModel vuelve a revisar el permiso antes de actuar. Las cuentas nuevas parten como Equipo de marketing (el mínimo) y el administrador les cambia el rol desde **Usuarios y roles** (ícono de engranaje en el inicio).

## APK firmado y llave .jks
El APK de release se firma con nuestra propia llave:

| Dato | Valor |
|---|---|
| Archivo de la llave | `keystore/atenas_equipo5.jks` |
| Alias | `atenas_equipo5` |
| Titular del certificado | Natalie Gallegos, Equipo 5 DSY1105, Duoc UC, Puente Alto, CL |
| Validez | 25 años |
| APK generado | `apk/AtenasOportunidades_Grupo5.apk` |

La firma está configurada en `app/build.gradle.kts`, en el bloque `signingConfigs { create("release") { ... } }`, y el `buildType` release la usa con `signingConfig = signingConfigs.getByName("release")`.

**Para volver a generar el APK firmado:** en Android Studio, **Build → Generate Signed App Bundle or APK → APK**, elegir `keystore/atenas_equipo5.jks` con el alias `atenas_equipo5`, variante **release** y **Create**. El archivo queda en `app/release/`.

![APK firmado generado](docs/capturas/apk-firmado.png)

![Llave .jks en la carpeta keystore](docs/capturas/llave-jks.png)

## Pruebas
| Tipo | Dónde | Cantidad | Resultado |
|---|---|---|---|
| Unitarias (JUnit 4 + MockK + coroutines-test) | `app/src/test/` | 145 | 145 pasan |
| De pantalla (Compose UI Test) | `app/src/androidTest/` | 5 | 5 pasan |
| Microservicio de oportunidades (JUnit 5 + MockMvc) | `atenas-api/src/test/` | 6 | 6 pasan |
| Microservicio de usuarios (JUnit 5 + MockMvc) | `usuarios-api/src/test/` | 11 | 11 pasan |

**Cobertura de la lógica (líneas):** repository 100 %, viewmodels 91 % y validacion 97 %. La interfaz (`ui/`) no entra en este número porque se prueba con las pruebas de pantalla.

Qué se prueba:
- **Repositorios:** `OportunidadRepository` (guardar, editar, eliminar, sincronizar, qué pasa cuando el servidor falla), `AuthRepository` (login con y sin servidor, registro, recuperación, perfil, roles y errores del servidor) y `FeriadoRepository` (conversión de la respuesta, fechas inválidas, próximo feriado). La API y la base de datos se simulan con **MockK**.
- **ViewModels:** los 12 ViewModels, con sus estados de carga, error y éxito.
- **Perfiles:** `PerfilTest` revisa los permisos de cada perfil, y `DetalleViewModelTest` comprueba que el ejecutivo no puede eliminar y que marketing no puede cambiar el estado ni eliminar.
- **Validaciones:** reglas de los formularios (campos vacíos, fechas imposibles, correo, teléfono, horario, reglas de estado, contraseña segura y código de recuperación).
- **Pantallas:** el login y el registro muestran los errores cuando los campos están vacíos, y la pantalla de feriados muestra la lista y el próximo feriado, o el mensaje de error con el botón "Reintentar" cuando no hay conexión.

**Cómo ejecutarlas en Android Studio:**
- Unitarias: clic derecho en la carpeta `app/src/test/java` → **Run 'Tests in…'**.
- Cobertura: clic derecho en la misma carpeta → **Run 'Tests in…' with Coverage**.
- De pantalla: con el emulador encendido, clic derecho en `app/src/androidTest/java` → **Run 'Tests in…'**.

![Pruebas unitarias](docs/capturas/pruebas-unitarias.png)

![Cobertura](docs/capturas/cobertura.png)

![Pruebas de pantalla](docs/capturas/pruebas-pantalla.png)

## Arquitectura (MVVM)
```
UI (Jetpack Compose + Material 3)
   │  eventos ↓            ↑ StateFlow
ViewModel (uno por pantalla)  ──→  validacion/
   │
Repository
   │                         │                              │
SQLite (local)     Retrofit → atenas-api · usuarios-api     Retrofit → Nager.Date
```

```
app/src/main/java/cl/duoc/gestionoportunidades/
├── MainActivity.kt
├── navigation/      Screen, NavigationEvent, AppNavigation
├── viewmodels/      Main, Login, Registro, Recuperar, Perfil, Usuarios, Inicio, Lista, OportunidadForm, Detalle, SeguimientoForm, Feriados
├── ui/
│   ├── screens/     Login, Registro, Recuperar, Perfil, Usuarios, Inicio, Lista, OportunidadForm, Detalle, SeguimientoForm, Feriados
│   ├── components/  Campos con validación, etiquetas de estado, indicadores
│   └── theme/       Tema Material 3
├── repository/      OportunidadRepository, AuthRepository, FeriadoRepository, Resultado, EstadoSync
├── data/
│   ├── local/       AtenasDbHelper, OportunidadDao, SeguimientoDao, SesionManager
│   ├── model/       Oportunidad, Seguimiento, Usuario, Perfil, Feriado, Catalogos, Fechas
│   └── remote/      Servicios Retrofit, DTOs y mapeo
├── di/              AppContainer
├── validacion/      ValidadorLogin, ValidadorUsuario, ValidadorOportunidad, ValidadorSeguimiento
└── nativo/          UbicacionHelper, FotoHelper, Recordatorios, RecordatorioReceiver
```

Las pantallas no navegan solas: le piden la navegación a `MainViewModel`, que emite un `NavigationEvent`, y `AppNavigation` lo ejecuta. Los ViewModels reciben sus repositorios por constructor, por eso se pueden probar con MockK sin levantar Android.

## Tecnologías
**App:** Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel + StateFlow · Corrutinas · SQLite · Retrofit 2 + Gson + OkHttp · AlarmManager · LocationManager · JUnit 4 · MockK · Compose UI Test
**Microservicios:** Java 17 · Spring Boot 3 · Spring Data JPA · H2 · BCrypt (spring-security-crypto) · JUnit 5 + MockMvc

## Planificación
Tablero Trello: https://trello.com/b/wLAJs7FL/atenas-oportunidades-ep2-dsy1105
