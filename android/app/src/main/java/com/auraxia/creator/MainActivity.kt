package com.auraxia.creator

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

private val Ink = Color(0xFF101116)
private val Accent = Color(0xFFFF3158)
private const val MAX_IMAGE_BYTES = 12 * 1024 * 1024

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AuraxCreatorApp(this) }
    }
}

@Composable
private fun AuraxCreatorApp(context: Context) {
    var product by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var script by remember { mutableStateOf("") }
    var presenter by remember { mutableStateOf("professional") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var notice by remember { mutableStateOf("Adicione seu produto e prepare o anúncio.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        photoUri = uri
        if (uri != null) notice = "Foto selecionada. Preencha o roteiro e envie seu projeto."
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Ink, surface = Color(0xFF1B1D25))) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text("AURAX IA", color = Accent, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("Seu estúdio de vídeos publicitários", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Crie anúncios com seu produto, roteiro e apresentador virtual.", color = Color.LightGray)
                SectionTitle("1. SEU PRODUTO")
                InputField(product, { product = it }, "Nome do produto")
                InputField(price, { price = it }, "Preço ou oferta")
                InputField(details, { details = it }, "Características e benefícios", 3)
                OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (photoUri == null) "＋  ESCOLHER FOTO DO PRODUTO" else "TROCAR FOTO DO PRODUTO")
                }
                photoUri?.let { uri ->
                    AsyncImage(model = uri, contentDescription = "Foto do produto selecionada", modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp))
                }
                SectionTitle("2. ROTEIRO DO ANÚNCIO")
                InputField(script, { script = it }, "Escreva seu roteiro ou descreva o anúncio...", 5)
                OutlinedButton(onClick = {
                    script = "Conheça $product! ${details.ifBlank { "Uma ótima opção para você." }} Aproveite por $price. Peça já o seu!"
                    notice = "Roteiro inicial criado. Revise o texto antes de enviar."
                }, modifier = Modifier.fillMaxWidth()) { Text("CRIAR ROTEIRO INICIAL") }
                SectionTitle("3. ESTILO DO APRESENTADOR")
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("professional" to "Profissional", "casual" to "Descontraído", "elegant" to "Elegante").forEach { (key, label) ->
                        FilterChip(selected = presenter == key, onClick = { presenter = key }, label = { Text(label) })
                    }
                }
                SectionTitle("4. PRODUÇÃO")
                Button(
                    enabled = !busy,
                    onClick = {
                        if (product.isBlank() || script.isBlank() || photoUri == null) {
                            notice = "Informe o produto, escolha uma foto e escreva o roteiro."
                        } else {
                            busy = true
                            notice = "Enviando seu projeto..."
                            scope.launch {
                                notice = withContext(Dispatchers.IO) {
                                    runCatching { submitProject(context, photoUri!!, product, price, details, script, presenter) }
                                        .getOrElse { "Não foi possível enviar: ${it.message ?: "erro de conexão"}" }
                                }
                                busy = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (busy) "ENVIANDO..." else "ENVIAR PROJETO PARA PRODUÇÃO", modifier = Modifier.padding(6.dp), fontWeight = FontWeight.Bold)
                }
                Text(notice, color = Color(0xFFFFC1CC))
                Text("A geração final será liberada quando o motor de IA e a GPU estiverem configurados no servidor.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

private fun submitProject(context: Context, uri: Uri, product: String, price: String, details: String, script: String, presenter: String): String {
    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    require(base.startsWith("https://")) { "Servidor HTTPS ainda não configurado nesta versão do aplicativo." }
    val assetId = uploadImage(context, uri, base)
    val payload = JSONObject().apply {
        put("product_name", product)
        put("price", price)
        put("description", details)
        put("script", script)
        put("presenter_style", presenter)
        put("language", "pt-BR")
        put("image_id", assetId)
    }
    val connection = (URL("$base/v1/jobs").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 20000
        doOutput = true
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
    }
    try {
        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        check(code in 200..299) { "Servidor respondeu HTTP $code: $response" }
        val job = JSONObject(response)
        return "Projeto recebido! Código: ${job.getString("id")}. Estado: aguardando configuração do motor de vídeo."
    } finally {
        connection.disconnect()
    }
}

private fun uploadImage(context: Context, uri: Uri, base: String): String {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: error("Não foi possível ler a foto selecionada.")
    require(bytes.isNotEmpty() && bytes.size <= MAX_IMAGE_BYTES) { "A foto deve ter até 12 MB." }
    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
    require(mime in setOf("image/jpeg", "image/png", "image/webp")) { "Formato não suportado. Use JPG, PNG ou WEBP." }
    val boundary = "Aurax-${UUID.randomUUID()}"
    val connection = (URL("$base/v1/assets/image").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 30000
        doOutput = true
        setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
    }
    try {
        connection.outputStream.use { out ->
            out.write("--$boundary\r\n".toByteArray())
            out.write("Content-Disposition: form-data; name=\"file\"; filename=\"product-image\"\r\n".toByteArray())
            out.write("Content-Type: $mime\r\n\r\n".toByteArray())
            out.write(bytes)
            out.write("\r\n--$boundary--\r\n".toByteArray())
        }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        check(code in 200..299) { "Falha no envio da foto (HTTP $code): $response" }
        return JSONObject(response).getString("id")
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun InputField(value: String, onValueChange: (String) -> Unit, hint: String, minLines: Int = 1) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(hint) },
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Accent,
            unfocusedBorderColor = Color.DarkGray
        )
    )
}
