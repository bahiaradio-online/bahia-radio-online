# Bahía Radio Online — Siempre contigo

Aplicación oficial nativa para Android de **Bahía Radio Online** (*Siempre contigo*), desarrollada en **Kotlin**, **Jetpack Compose** y **Media3 (`ExoPlayer` + `MediaLibraryService`)**.

- 🌐 **Enlace en vivo / Reproductor web (abre la app si está instalada):** [bahiaradio-online.github.io/envivo](https://bahiaradio-online.github.io/envivo)
- 📱 **Última versión Android (APK firmado):** [GitHub Releases](https://github.com/bahiaradio-online/bahia-radio-online/releases/latest)
- 📻 **Página en ForceLatinRadio:** [services.forcelatinradio.com/radio/bahia-radio-online](https://services.forcelatinradio.com/radio/bahia-radio-online)

---

## Características principales (`v2.2.0`)

- **Primera apertura** · «Escuchar ahora» inicia el directo y «Explorar la emisora» abre el historial. Los enlaces de la radio conservan su destino. Puedes revisar los permisos desde Ajustes → Reproductor y avisos. No se necesita una cuenta.
- **Navegación** · En vivo, Explorar, Biblioteca y Mi Bahía. El botón + abre pedidos, saludos y compartir. En pantallas anchas se usa una barra lateral y, cuando hay espacio, la portada y el reproductor se ven en paralelo.
- **Explorar** · Consulta el historial, descubre los artistas que más aparecen en las últimas emisiones y abre la agenda semanal. La agenda también está junto al botón de pedidos en el reproductor.
- **Biblioteca** · Las favoritas se guardan en el dispositivo. Las últimas 50 canciones distintas escuchadas y los últimos 50 pedidos distintos enviados durante la sesión se mantienen solo en memoria. Un pedido enviado no garantiza que la emisora lo programe.
- **Mi Bahía** · Reúne ajustes, recordatorios, temporizador, alarma y recuentos locales. La vibración de navegación se puede desactivar en Ajustes → Reproductor y avisos.
- **Material 3 Expressive** · La portada ocupa el centro del reproductor. Toca la señal para cambiar de fuente, desliza la imagen para cambiar de portada o tócala para abrir la vista inmersiva.
- **Ajustes → Personalización** · Elige el color dinámico o una de cinco paletas fijas, el marco (Álbum, Disco u Onda) y una de seis portadas. La vista previa refleja los cambios y se guardan automáticamente. «Restablecer diseño» recupera la combinación inicial y conserva tus favoritas, el tema y las preferencias de reproducción.
- **Accesibilidad** · La barra flotante reúne los controles de reproducción. TalkBack identifica la señal y el perfil de sonido activos, el estado del reproductor y la canción sobre la que actúa cada botón. Usa el botón «Anunciar qué está sonando» para escuchar los datos de la emisión.
- **Galería** · Las portadas son imágenes estáticas. «Canción actual» usa la carátula de la canción cuando la emisora la facilita. El audio en directo requiere conexión.
- **Identidad** · El [logo](assets/bahia_radio_logo.svg), la portada Pacífico y el [banner para compartir](docs/assets/bahia-pacifico-210.jpg) se usan también en el [sitio web](https://github.com/bahiaradio-online/bahiaradio-online.github.io).

- **Apariencia y navegación** · Tema del sistema, claro u oscuro en Ajustes → Apariencia. Las pestañas conservan los filtros y la posición de lectura. El movimiento se puede desactivar en Ajustes → Reproductor y avisos.

- **Reproducción 24/7 en segundo plano y reconexión inteligente:** Funciona con la pantalla bloqueada, controles en notificación/Bluetooth y reconexión automática ante cambios de Wi-Fi o datos móviles.
- **Respaldo automático de señal:** Conecta primero a Directo HD (`:9532/live`), con salto automático a **HLS (`.m3u8`)** y **HTTPS MP3** (`443`).
- **Metadatos en tiempo real, caché persistente y carátulas HD:** Consume `/api/radios/bahia-radio-online/sonando`, historial `/widget/historial` y programación `/programacion`, con caché en disco de imágenes y datos para carga instantánea.
- **Mosaico rápido y widget de escritorio:** Enciende o pausa la emisora en un toque desde la cortina de Android (*Quick Settings Tile*) o el widget de pantalla de inicio.
- **Android Auto:** Soporte nativo mediante `MediaLibraryService` para escuchar desde el vehículo.
- **Perfiles de sonido y despertador:** Perfiles de ecualización (*Normal*, *Voz clara en cabina*, *Bajos suaves*, *Modo nocturno*), ecualizador del sistema y alarma diaria con subida gradual de volumen (*fade-in*).
- **Aviso de locutor en vivo y programación semanal:** Banner destacado, notificación opcional al entrar un locutor a cabina, programación semanal nativa con recordatorios locales y acción rápida «¿Qué suena?».
- **Peticiones, favoritas, temporizador y actualizaciones OTA:** Buscador nativo de canciones, favoritas con filtro, saludo por WhatsApp, apagado gradual de 5 segundos y descarga directa de nuevas versiones desde GitHub Releases.

---

## Compilación y pruebas

```bash
./gradlew testDebugUnitTest assembleDebug
```

La compilación de prueba se instala como **Bahía Preview** (`com.bahiaradio.online.preview`) y puede convivir con la versión oficial.

Para compilar una versión Release firmada localmente, coloca tu archivo en `keystore/bahia-radio-release.jks` y define las variables `BAHIA_KS_PASS`, `BAHIA_KEY_PASS` y `BAHIA_KEY_ALIAS` (o crea `keystore/keystore.properties`, excluido en `.gitignore`):

```bash
./gradlew testDebugUnitTest assembleRelease
```

Los lanzamientos oficiales se compilan, verifican criptográficamente contra la firma anterior y publican automáticamente mediante **GitHub Actions** al etiquetar una versión (`v*`).
