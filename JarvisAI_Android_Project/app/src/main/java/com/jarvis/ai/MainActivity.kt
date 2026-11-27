package com.jarvis.ai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

// TODO: replace with your deployed HTTPS backend URL (see backend/).
const val BACKEND_URL = "https://YOUR_BACKEND_DOMAIN/chat"

private val Bg = Color(0xFF050B18)
private val Panel = Color(0xFF0A1830)
private val Cyan = Color(0xFF00D4FF)
private val DeepBlue = Color(0xFF0A5FFF)
private val TextLight = Color(0xFFE6F6FF)

data class Msg(val role: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cyan,
                    background = Bg,
                    surface = Panel,
                    onSurface = TextLight,
                    onBackground = TextLight
                )
            ) {
                JarvisApp()
            }
        }
    }
}

suspend fun askBackend(history: List<Msg>): String = withContext(Dispatchers.IO) {
    val body = JSONObject().put(
        "messages",
        JSONArray().apply {
            history.forEach { put(JSONObject().put("role", it.role).put("content", it.text)) }
        }
    )
    val conn = URL(BACKEND_URL).openConnection() as HttpURLConnection
    try {
        conn.requestMethod = "POST"
        conn.connectTimeout = 15000
        conn.readTimeout = 60000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/json")
        conn.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.readText().orEmpty()
        if (code !in 200..299) error("Server error $code")
        JSONObject(text).getString("reply")
    } finally {
        conn.disconnect()
    }
}

@Composable
fun JarvisApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember {
        mutableStateListOf(Msg("assistant", "Good day. JARVIS online. How can I help?"))
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.getDefault()
                tts = engine
            }
        }
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || busy) return
        messages.add(Msg("user", clean))
        input = ""
        busy = true
        scope.launch {
            try {
                val reply = askBackend(messages.toList())
                messages.add(Msg("assistant", reply))
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis-reply")
            } catch (e: Exception) {
                messages.add(Msg("assistant", "I couldn't reach my backend. Check BACKEND_URL and your connection."))
            } finally {
                busy = false
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (spoken != null) send(spoken)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Bg, Color(0xFF081A3A))))
            .systemBarsPadding()
            .imePadding()
            .padding(12.dp)
    ) {
        Text(
            "J.A.R.V.I.S",
            color = Cyan,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                val mine = m.role == "user"
                Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(
                        m.text,
                        color = TextLight,
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .border(1.dp, if (mine) DeepBlue else Cyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .background(if (mine) DeepBlue.copy(alpha = 0.35f) else Panel, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    )
                }
            }
            if (busy) {
                item { Text("Thinking…", color = Cyan.copy(alpha = 0.7f), modifier = Modifier.padding(start = 4.dp)) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message", color = TextLight.copy(alpha = 0.5f)) },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Cyan,
                    unfocusedBorderColor = DeepBlue,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    cursorColor = Cyan
                )
            )
            FilledIconButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS")
                    }
                    try {
                        speechLauncher.launch(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Speech recognition isn't available on this device", Toast.LENGTH_LONG).show()
                    }
                },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = DeepBlue)
            ) { Text("🎤") }
            Button(
                onClick = { send(input) },
                enabled = !busy && input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)
            ) { Text("Send") }
        }
    }
}
