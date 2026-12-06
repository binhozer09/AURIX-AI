package com.auraxia.creator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

private val Ink = Color(0xFF101116)
private val Accent = Color(0xFFFF3158)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AuraxCreatorApp() }
    }
}

@Composable
private fun AuraxCreatorApp() {
    var product by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var script by remember { mutableStateOf("") }
    var presenter by remember { mutableStateOf("Profissional") }
    var notice by remember { mutableStateOf("Preencha os dados para preparar seu anúncio.") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Ink, surface = Color(0xFF1B1D25))) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("AURAX IA", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("Seu estúdio de vídeos publicitários", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Transforme a apresentação do seu produto em um anúncio com apresentador virtual.", color = Color.LightGray)
                SectionTitle("1. SEU PRODUTO")
                InputField(product, { product = it }, "Nome do produto")
                InputField(price, { price = it }, "Preço ou oferta")
                InputField(details, { details = it }, "Características e benefícios", 3)
                OutlinedButton(onClick = { notice = "O seletor de foto será conectado ao envio seguro na próxima etapa." }, modifier = Modifier.fillMaxWidth()) { Text("＋  ADICIONAR FOTO DO PRODUTO") }
                SectionTitle("2. ROTEIRO DO ANÚNCIO")
                InputField(script, { script = it }, "Escreva seu roteiro ou descreva o anúncio...", 5)
                OutlinedButton(onClick = {
                    script = "Conheça $product! ${'$'}{details.ifBlank { "Uma ótima opção para você." }} Aproveite por $price. Peça já o seu!"
                    notice = "Roteiro inicial criado. Edite o texto antes de produzir."
                }, modifier = Modifier.fillMaxWidth()) { Text("CRIAR ROTEIRO INICIAL") }
                SectionTitle("3. APRESENTADOR")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Profissional", "Descontraído", "Elegante").forEach { style ->
                        FilterChip(selected = presenter == style, onClick = { presenter = style }, label = { Text(style) })
                    }
                }
                SectionTitle("4. GERAR VÍDEO")
                Button(onClick = {
                    notice = if (product.isBlank() || script.isBlank()) "Informe o produto e o roteiro para continuar." else "Projeto preparado. O motor de vídeo ainda precisa ser instalado e conectado ao servidor."
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text("PREPARAR MEU VÍDEO", modifier = Modifier.padding(6.dp), fontWeight = FontWeight.Bold)
                }
                Text(notice, color = Color(0xFFFFC1CC))
                Text("A geração final será ativada após configurar o servidor de IA e a GPU.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(value: String) { Text(value, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold) }

@Composable
private fun InputField(value: String, onValueChange: (String) -> Unit, hint: String, minLines: Int = 1) {
    OutlinedTextField(value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), placeholder = { Text(hint) }, minLines = minLines, shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Accent, unfocusedBorderColor = Color.DarkGray))
}
