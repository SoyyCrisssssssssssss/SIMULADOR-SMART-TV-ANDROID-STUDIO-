package com.example.smarttv
// Asegúrate de tener estos imports al inicio del archivo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import android.media.MediaPlayer
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlin.random.Random
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.TextStyle



// Define estas clases de datos fuera de las funciones composables
data class StreamingPlatform(val name: String, val logoRes: Int)
data class Content(val title: String, val description: String, val imageRes: Int)
data class Trailer(val title: String, val imageRes: Int, val category: String, val url: String )

data class Album(val id: Int, val title: String, val coverRes: Int, val songs: List<Song>)
data class Song(
    val id: Int,
    val title: String,
    val duration: String,
    val artist: String,
    val coverRes: Int,
    val audioRes: Int
)
data class Movie(
    val id: Int,
    val title: String,
    val description: String,
    val genre: String,
    val coverRes: Int,
    val bannerRes: Int // NUEVO: imagen horizontal
)


data class TVFunction(val name: String, val iconRes: Int)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartTVApp()
        }
    }
}



@Composable
fun SmartTVApp() {
    var showWelcome by remember { mutableStateOf(true) }

    if (showWelcome) {
        WelcomeScreen {
            showWelcome = false
        }
    } else {
        HomeScreen()
    }
}


@Composable
fun WelcomeScreen(onFinish: () -> Unit) {
    var currentTime by remember { mutableStateOf(getFormattedTime()) }
    var currentDate by remember { mutableStateOf(getFormattedDate()) }
    val weatherState = remember { mutableStateOf("Soleado • 28°C") }

    // Actualiza la hora cada segundo
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            currentTime = getFormattedTime()
            currentDate = getFormattedDate()
        }
    }

    // Oculta pantalla después de 15 segundos
    LaunchedEffect(Unit) {
        delay(15000L)
        onFinish()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Fondo con imagen de Goku
        Image(
            painter = painterResource(id = R.drawable.goku),
            contentDescription = "Fondo de bloqueo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Degradado para mejor legibilidad
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent),
                        startY = 0f,
                        endY = 600f
                    )
                )
        )

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Clima en la parte superior
            Column(
                modifier = Modifier.align(Alignment.End),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Puebla Zaragoza",
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = weatherState.value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Hora y fecha centrada - Versión sin sombra
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentTime,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentDate,
                    fontSize = 20.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Espacio inferior (para balance visual)
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// Función para obtener la fecha formateada
fun getFormattedDate(): String {
    val formatoFecha = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
    return formatoFecha.format(Date())
}

// Función para obtener la hora formateada (ya la tenías)
// Función para obtener la hora formateada CON SEGUNDOS
fun getFormattedTime(): String {
    val formatoHora = SimpleDateFormat("HH:mm:ss", Locale.getDefault())  // <- Añade :ss para segundos
    return formatoHora.format(Date())
}

@Composable
fun HomeScreen() {
    var selectedPlatform by remember { mutableStateOf<String?>(null) }

    val platforms = listOf(
        StreamingPlatform("Netflix", R.drawable.netflix_logo),
        StreamingPlatform("Prime Video", R.drawable.prime_logo),
        StreamingPlatform("HBO", R.drawable.hbo_logo),
        StreamingPlatform("YouTube", R.drawable.youtube_logo),
        StreamingPlatform("Disney+", R.drawable.disney_logo)
    )

    val featuredContent = listOf(
        Content(
            "Ticket To Paradise",
            "A divorced couple travels to Bali to stop their daughter from making a big mistake.",
            R.drawable.ticket_to_paradise
        )
    )

    val trailers = listOf(
        Trailer(
            "Avengers: Endgame",
            R.drawable.avengers,
            "Action",
            "https://www.youtube.com/watch?v=TcMBFSGVi1c"
        ),
        Trailer(
            "Interstellar",
            R.drawable.interstellar,
            "Sci-Fi",
            "https://www.youtube.com/watch?v=zSWdZVtXT7E"
        ),
        Trailer(
            "The Batman",
            R.drawable.batman,
            "Action",
            "https://www.youtube.com/watch?v=mqqft2x_Aa4"
        ),
        Trailer(
            "Dune",
            R.drawable.dune,
            "Sci-Fi",
            "https://www.youtube.com/watch?v=n9xhJrPXop4"
        ),
        Trailer(
            "Encanto",
            R.drawable.encanto,
            "Animation",
            "https://www.youtube.com/watch?v=CaimKeDcudo"
        )
    )


    val tvFunctions = listOf(
        TVFunction("TV", R.drawable.ic_tv),
        TVFunction("Components", R.drawable.ic_components),
        TVFunction("Settings", R.drawable.ic_settings),
        TVFunction("Network", R.drawable.ic_network),
        TVFunction("Sound", R.drawable.ic_sound)
    )

    val extraPlatforms = listOf(
        StreamingPlatform("Spotify", R.drawable.spotify_logo),
        StreamingPlatform("Películas", R.drawable.peliculas_logo),
        StreamingPlatform("Videojuego", R.drawable.videojuego_logo)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedPlatform) {
            "Spotify" -> SpotifyScreen(onBack = { selectedPlatform = null })
            "Películas" -> MoviesScreen(onBack = { selectedPlatform = null })
            "Videojuego" -> RaceGameScreen(onBack = { selectedPlatform = null })
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    TopNavigationBar()
                    Spacer(modifier = Modifier.height(24.dp))

                    FeaturedContent(content = featuredContent[0])
                    Spacer(modifier = Modifier.height(32.dp))

                    SectionTitle("Favorite Apps")
                    PlatformsRow(platforms = platforms, onPlatformClick = { platformName ->
                        selectedPlatform = platformName
                    })
                    Spacer(modifier = Modifier.height(32.dp))

                    SectionTitle("Working Platforms")
                    PlatformsRow(platforms = extraPlatforms, onPlatformClick = { platformName ->
                        selectedPlatform = platformName
                    })
                    Spacer(modifier = Modifier.height(32.dp))

                    SectionTitle("Featured Trailers")
                    TrailersRow(trailers = trailers)
                    Spacer(modifier = Modifier.height(32.dp))

                    SectionTitle("TV Functions")
                    TVFunctionsRow(functions = tvFunctions)
                }
            }
        }
    }
}



// Componentes reutilizables:

@Composable
fun TopNavigationBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Parte izquierda - Menú de navegación
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Search",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
            Text(
                text = "Home",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Live",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
            Text(
                text = "Shop",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
        }

        // Parte derecha - Iconos
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de notificaciones
            IconButton(
                onClick = { /* Acción de notificaciones */ },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_notifications),
                    contentDescription = "Notificaciones",
                    tint = Color.White
                )
            }

            // Icono de ajustes
            IconButton(
                onClick = { /* Acción de ajustes */ },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_settings),
                    contentDescription = "Ajustes",
                    tint = Color.White
                )
            }

            // Foto de perfil
            Image(
                painter = painterResource(id = R.drawable.ic_profile),
                contentDescription = "Perfil",
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White, CircleShape)
                    .clickable { /* Acción de perfil */ },
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun TVFunctionsRow(functions: List<TVFunction>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp) // altura fija para que sea visible
    ) {
        items(functions) { function ->
            TVFunctionItem(function)
        }
    }
}

@Composable
fun TVFunctionItem(function: TVFunction) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(200.dp)  // Un poco más ancho
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)  // Más grande
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF333333))
                .shadow(6.dp, RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = function.iconRes),
                contentDescription = function.name,
                modifier = Modifier
                    .size(56.dp)  // Imagen más grande
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = function.name,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun PlatformsRow(
    platforms: List<StreamingPlatform>,
    onPlatformClick: (String) -> Unit
) {
    val context = LocalContext.current

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        items(platforms) { platform ->
            PlatformItem(platform = platform, onClick = {
                when (platform.name) {
                    "YouTube" -> context.openUrlOrApp("https://www.youtube.com/")
                    "Netflix" -> context.openUrlOrApp("https://www.netflix.com/")
                    "Prime Video" -> context.openUrlOrApp("https://www.primevideo.com/")
                    "HBO" -> context.openUrlOrApp("https://www.hbomax.com/")
                    else -> onPlatformClick(platform.name) // para tus propias pantallas internas
                }
            })
        }
    }
}


fun Context.openUrlOrApp(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    // Verifica si hay app que pueda abrir el intent
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    } else {
        // No hay app, abre navegador o muestra error
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}


@Composable
fun TrailersRow(trailers: List<Trailer>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp) // altura fija para que sea visible
    ) {
        items(trailers) { trailer ->
            TrailerItem(trailer)
        }
    }
}

// Componente para los trailers
@Composable
fun TrailerItem(trailer: Trailer) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .width(240.dp)
            .clickable {
                // Abrir URL del tráiler en navegador o app
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trailer.url))
                context.startActivity(intent)
            }
    ) {
        Box(
            modifier = Modifier
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF444444))
                .shadow(8.dp, RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = trailer.imageRes),
                contentDescription = trailer.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = trailer.category,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = trailer.title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}



@Composable
fun FeaturedContent(content: Content) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Google TV",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.DarkGray)
        ) {
            // Imagen del contenido destacado
            Image(
                painter = painterResource(id = content.imageRes),
                contentDescription = content.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x80000000)),
                            startY = 0.5f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = content.title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = content.description,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PlatformItem(platform: StreamingPlatform, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }  // <-- Aquí se agrega click
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF222222))
                .border(3.dp, Color(0xFF555555), RoundedCornerShape(16.dp))
                .shadow(8.dp, RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = platform.logoRes),
                contentDescription = platform.name,
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = platform.name,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}



@Composable
fun SectionRow(title: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(5) { index ->
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF333333))
                ) {
                    Text(
                        text = "Item ${index + 1}",
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}




@Composable
fun SpotifyScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    val albums = remember {
        listOf(
            Album(
                id = 1,
                title = "Atrevido",
                coverRes = R.drawable.atre,
                songs = listOf(
                    Song(1, "2.0.1.9", "3:15", "Trueno", R.drawable.atre, R.raw.dosuno),
                    Song(2, "Mamichula", "4:20", "Trueno", R.drawable.atre, R.raw.mami),
                    Song(3, "Background", "2:50", "Trueno", R.drawable.atre, R.raw.background),
                )
            ),
            Album(
                id = 2,
                title = "Ameri",
                coverRes = R.drawable.ame,
                songs = listOf(
                    Song(4, "Nueva Era", "3:40", "Duki", R.drawable.ame, R.raw.nueva),
                    Song(5, "Ameri", "4:10", "Duki", R.drawable.ame, R.raw.ameri)
                )
            ),
            Album(
                id = 3,
                title = "Un verano sin ti",
                coverRes = R.drawable.verano,
                songs = listOf(
                    Song(6, "Ojitos lindos", "5:00", "Bad Bunny", R.drawable.verano, R.raw.ojitos)
                )
            )
        )
    }

    var selectedAlbum by remember { mutableStateOf(albums[0]) }
    var selectedSongIndex by remember { mutableStateOf<Int?>(null) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    fun playSongAt(index: Int) {
        mediaPlayer?.release()
        val song = selectedAlbum.songs[index]
        mediaPlayer = MediaPlayer.create(context, song.audioRes).apply {
            start()
        }
        isPlaying = true
        selectedSongIndex = index
    }

    LaunchedEffect(selectedSongIndex) {
        selectedSongIndex?.let { index ->
            playSongAt(index)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Botón "Volver" añadido aquí
        Text(
            text = "← Volver",
            color = Color(0xFF1DB954),
            fontSize = 18.sp,
            modifier = Modifier
                .padding(16.dp)
                .clickable {
                    mediaPlayer?.release()
                    mediaPlayer = null
                    onBack()
                }
        )

        Row(modifier = Modifier.weight(1f)) {
            // Mis Albums (izquierda)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .background(Color(0xFF121212))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Mis Albums",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    items(albums) { album ->
                        AlbumItem(album, isSelected = album == selectedAlbum) {
                            selectedAlbum = album
                            selectedSongIndex = null
                            mediaPlayer?.release()
                            mediaPlayer = null
                        }
                    }
                }
            }

            // Lista de canciones + controles (derecha) con fondo difuminado
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(3f)
            ) {
                // Imagen de fondo difuminada (baja opacidad)
                Image(
                    painter = painterResource(id = selectedAlbum.coverRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.15f
                )

                // Overlay negro semi-transparente para resaltar texto
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                )

                // Contenido principal encima
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        text = selectedAlbum.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(selectedAlbum.songs) { index, song ->
                            SongItem(
                                song = song,
                                isSelected = selectedSongIndex == index,
                                onClick = { selectedSongIndex = index }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Controles: Regresar, Play/Pause, Siguiente
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Regresar
                        IconButton(onClick = {
                            mediaPlayer?.release()
                            mediaPlayer = null
                            isPlaying = false
                            onBack()
                        }) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_back),
                                contentDescription = "Regresar",
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(32.dp))

                        // Play/Pause
                        IconButton(onClick = {
                            mediaPlayer?.let {
                                if (it.isPlaying) {
                                    it.pause()
                                    isPlaying = false
                                } else {
                                    it.start()
                                    isPlaying = true
                                }
                            }
                        }) {
                            Image(
                                painter = painterResource(
                                    id = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                                ),
                                contentDescription = if (isPlaying) "Pausa" else "Reproducir",
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(32.dp))

                        // Siguiente
                        IconButton(onClick = {
                            selectedSongIndex?.let {
                                val nextIndex = (it + 1) % selectedAlbum.songs.size
                                selectedSongIndex = nextIndex
                            }
                        }) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_next),
                                contentDescription = "Siguiente",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun SongItem(song: Song, isSelected: Boolean, onClick: () -> Unit) {
    val textColor = if (isSelected) Color(0xFF1DB954) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = song.title,
            color = textColor,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = song.duration,
            color = textColor.copy(alpha = 0.7f),
            fontSize = 14.sp
        )
    }
}


@Composable
fun AlbumItem(album: Album, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color(0xFF1DB954) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = album.coverRes),
            contentDescription = album.title,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = album.title,
            color = Color.White,
            fontSize = 16.sp
        )
    }
}


//pelis
@Composable
fun MoviesScreen(onBack: () -> Unit) {
    val allMovies = listOf(
        Movie(1, "Inception", "A mind-bending thriller by Christopher Nolan.", "Sci-Fi",
            R.drawable.inception, R.drawable.inception_banner),

        Movie(2, "The Shawshank Redemption", "Two imprisoned men bond over years.", "Drama",
            R.drawable.shawshank, R.drawable.shawshank_banner),

        Movie(3, "Avengers: Endgame", "Superheroes unite to save the universe.", "Action",
            R.drawable.endgame, R.drawable.endgame_banner),

        Movie(4, "Interstellar", "Journey through space and time.", "Sci-Fi",
            R.drawable.interstellar2, R.drawable.interstellar2_banner),

        Movie(5, "The Godfather", "Crime family saga.", "Drama",
            R.drawable.godfather, R.drawable.godfather_banner),

        Movie(6, "Frozen", "Animated musical adventure.", "Animation",
            R.drawable.frozen, R.drawable.frozen_banner),

        Movie(7, "Joker", "A troubled man's descent into madness.", "Drama",
            R.drawable.joker, R.drawable.joker_banner)
    )

    val genres = listOf("All", "Action", "Drama", "Sci-Fi", "Animation")

    var searchQuery by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) } // NUEVO: estado para la película seleccionada

    val filteredMovies = allMovies.filter { movie ->
        (selectedGenre == "All" || movie.genre == selectedGenre) &&
                movie.title.contains(searchQuery, ignoreCase = true)
    }

    // Si hay película seleccionada, mostramos la "pantalla de preparación"
    selectedMovie?.let { movie ->
        MoviePreviewScreen(movie = movie, onBack = { selectedMovie = null })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
    ) {
        Text(
            text = "← Volver",
            color = Color(0xFF1DB954),
            fontSize = 18.sp,
            modifier = Modifier
                .padding(8.dp)
                .clickable { onBack() }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar película", color = Color.White) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(genres) { genre ->
                FilterChip(
                    selected = genre == selectedGenre,
                    onClick = { selectedGenre = genre },
                    label = { Text(genre) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1DB954),
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF2C2C2C),
                        labelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredMovies) { movie ->
                MovieItem(movie, onClick = { selectedMovie = movie })
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
            .clickable { onClick() } // ahora llama a onClick
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = movie.coverRes),
            contentDescription = movie.title,
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = movie.description,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                maxLines = 3
            )
        }
    }
}

@Composable
fun MoviePreviewScreen(movie: Movie, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
    ) {
        // Botón de volver
        Text(
            text = "← Volver",
            color = Color(0xFF1DB954),
            fontSize = 18.sp,
            modifier = Modifier
                .padding(16.dp)
                .clickable { onBack() }
        )

        // Banner de la película (usando bannerRes)
        Image(
            painter = painterResource(id = movie.bannerRes), // ← Esto usa el banner específico
            contentDescription = "Banner de ${movie.title}",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Título grande (como en tu imagen)
        Text(
            text = movie.title.toUpperCase(),
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Título normal (debajo)
        Text(
            text = movie.title,
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Descripción
        Text(
            text = movie.description,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Botón de reproducción
        Button(
            onClick = { /* Lógica para reproducir */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1DB954)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "VER AHORA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
 //jueguito
 fun ClosedFloatingPointRange<Float>.random() = Random.nextFloat() * (endInclusive - start) + start

data class Obstacle(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val bitmap: ImageBitmap
)

@Composable
fun RaceGameScreen(onBack: () -> Unit) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp.value
    val trackWidth = screenWidth * 0.8f
    val trackLeft = (screenWidth - trackWidth) / 2f

    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    var carX by remember { mutableStateOf(screenWidth / 2f) }
    var carSpeed by remember { mutableStateOf(0f) }
    var score by remember { mutableStateOf(0) }
    var gameTime by remember { mutableStateOf(0) }
    var obstacles by remember { mutableStateOf(emptyList<Obstacle>()) }
    var isGameOver by remember { mutableStateOf(false) }

    val maxSpeed = 15f
    val acceleration = 0.5f
    val deceleration = 0.2f
    val obstacleSpeed = 5f

    val carBitmap = ImageBitmap.imageResource(id = R.drawable.carro)
    val carMalosBitmaps = listOf(
        ImageBitmap.imageResource(id = R.drawable.carromalo),
        ImageBitmap.imageResource(id = R.drawable.carromalo2),
        ImageBitmap.imageResource(id = R.drawable.carromalo3),
    )

    val roadColors = listOf(
        Color(0xFF4CAF50) to Color(0xFF388E3C),
        Color(0xFF795548) to Color(0xFF5D4037),
        Color(0xFF607D8B) to Color(0xFF455A64)
    )
    val (roadColor, roadBorderColor) = remember { roadColors.random() }

    LaunchedEffect(Unit) {
        while (true) {
            val delayTime = (2000L - (gameTime * 10).toLong()).coerceAtLeast(500L)
            delay(delayTime)
            if (!isGameOver) {
                val bmp = carMalosBitmaps.random()
                obstacles = obstacles + Obstacle(
                    x = (trackLeft + 20f..trackLeft + trackWidth - 60f).random(),
                    y = -100f,
                    width = 60f,
                    height = 60f,
                    bitmap = bmp
                )
            }
            delay(100L)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            if (!isGameOver) {
                delay(1000L)
                gameTime++
                score = gameTime * 10
            }
            delay(100L)
        }
    }

    LaunchedEffect(carSpeed, carX) {
        while (true) {
            if (!isGameOver) {
                carX += carSpeed
                carX = carX.coerceIn(trackLeft + 30f, trackLeft + trackWidth - 30f)

                if (carSpeed > 0f) {
                    carSpeed = (carSpeed - deceleration).coerceAtLeast(0f)
                }

                obstacles = obstacles.map { it.copy(y = it.y + obstacleSpeed + (gameTime / 5f)) }
                    .filter { it.y < (boxSize.height + 100) }

                val carRect = Rect(
                    left = carX - 30f,
                    top = (boxSize.height - 100).toFloat(),
                    right = carX + 30f,
                    bottom = (boxSize.height - 40).toFloat()
                )

                obstacles.forEach { obstacle ->
                    val obstacleRect = Rect(
                        left = obstacle.x,
                        top = obstacle.y,
                        right = obstacle.x + obstacle.width,
                        bottom = obstacle.y + obstacle.height
                    )
                    if (carRect.overlaps(obstacleRect)) {
                        isGameOver = true
                    }
                }
            }
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { boxSize = it }
            .background(Color(0xFF1A237E))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (offset.x < boxSize.width / 2) {
                        carX = (carX - 30f).coerceAtLeast(trackLeft + 30f)
                    } else {
                        carX = (carX + 30f).coerceAtMost(trackLeft + trackWidth - 30f)
                    }
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < 0) {
                        if (carSpeed < maxSpeed) carSpeed += acceleration
                    } else if (dragAmount > 0) {
                        carSpeed = (carSpeed - acceleration * 2).coerceAtLeast(0f)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            repeat(100) {
                drawCircle(
                    color = Color.White,
                    radius = Random.nextInt(1, 4).toFloat(),
                    center = Offset(
                        x = Random.nextFloat() * size.width,
                        y = Random.nextFloat() * size.height / 2
                    ),
                    alpha = 0.8f
                )
            }

            drawRect(
                color = roadColor,
                topLeft = Offset(trackLeft, 0f),
                size = Size(trackWidth, size.height)
            )

            repeat((size.height / 100).toInt()) { i ->
                drawRect(
                    color = Color.Yellow,
                    topLeft = Offset(
                        x = size.width / 2 - 20f,
                        y = i * 100f + (gameTime * 10) % 100f
                    ),
                    size = Size(40f, 20f)
                )
            }

            drawLine(
                color = roadBorderColor,
                start = Offset(trackLeft, 0f),
                end = Offset(trackLeft, size.height),
                strokeWidth = 10f
            )
            drawLine(
                color = roadBorderColor,
                start = Offset(trackLeft + trackWidth, 0f),
                end = Offset(trackLeft + trackWidth, size.height),
                strokeWidth = 10f
            )

            obstacles.forEach { obstacle ->
                drawImage(
                    image = obstacle.bitmap,
                    dstSize = IntSize(obstacle.width.toInt(), obstacle.height.toInt()),
                    dstOffset = IntOffset(obstacle.x.toInt(), obstacle.y.toInt())
                )
            }

            drawImage(
                image = carBitmap,
                dstSize = IntSize(60, 60),
                dstOffset = IntOffset((carX - 30f).toInt(), (size.height - 100f).toInt())
            )
        }

        Text(
            text = "Puntuación: $score",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        )

        if (isGameOver) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡GAME OVER!",
                    color = Color.Red,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Puntuación final: $score",
                    color = Color.White,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                Button(
                    onClick = {
                        carX = screenWidth / 2f
                        carSpeed = 0f
                        score = 0
                        gameTime = 0
                        obstacles = emptyList()
                        isGameOver = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("Reiniciar", fontSize = 18.sp)
                }
                Button(
                    onClick = onBack,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("Menú Principal", fontSize = 18.sp)
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewHomeScreen() {
    SmartTVApp()
}


