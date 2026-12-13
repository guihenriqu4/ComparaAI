package com.ufu.comparaai.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import java.util.Locale

val Azul = Color(0xFF1A4B9C)
val Fundo = Color(0xFFF5F6FA)
val Cinza = Color(0xFF5F6B80)
val Borda = Color(0xFFD8DDE8)
val Vermelho = Color(0xFFB3261E)
const val LIMITE_RC = 0.10

@Composable
fun ComparaTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(primary = Azul, background = Fundo, surface = Color.White),
    content = content
)

/** Formata decimais em PT-BR (vírgula). */
fun Double.br(casas: Int = 4): String = String.format(Locale("pt", "BR"), "%.${casas}f", this)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaBase(
    titulo: String,
    onVoltar: (() -> Unit)? = null,
    rodape: (@Composable ColumnScope.() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) = Scaffold(
    containerColor = Fundo,
    topBar = {
        TopAppBar(
            title = { Text(titulo, fontSize = 20.sp) },
            navigationIcon = {
                if (onVoltar != null) IconButton(onClick = onVoltar) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Azul, titleContentColor = Color.White, navigationIconContentColor = Color.White
            )
        )
    },
    bottomBar = {
        if (rodape != null) Surface(color = Fundo, shadowElevation = 4.dp) {
            Column(
                Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = rodape
            )
        }
    }
) { p ->
    Column(
        Modifier.padding(p).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp), content = conteudo
    )
}

@Composable
fun Cartao(
    modifier: Modifier = Modifier, cor: Color = Color.White, borda: Color = Borda,
    conteudo: @Composable ColumnScope.() -> Unit
) = Surface(modifier.fillMaxWidth(), RoundedCornerShape(12.dp), color = cor, border = BorderStroke(1.dp, borda)) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = conteudo)
}

@Composable
fun BotaoPrimario(texto: String, onClick: () -> Unit, habilitado: Boolean = true) =
    Button(onClick, Modifier.fillMaxWidth().height(48.dp), enabled = habilitado) { Text(texto) }

@Composable
fun BotaoSecundario(texto: String, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth().height(48.dp)) { Text(texto) }

@Composable
fun Titulo(texto: String) = Text(texto, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

@Composable
fun Legenda(texto: String, cor: Color = Cinza) = Text(texto, fontSize = 13.sp, color = cor)

@Composable
fun Barra(fracao: Double, modifier: Modifier = Modifier, cor: Color = Azul) =
    Box(modifier.height(10.dp).background(Color(0xFFE8ECF5), RoundedCornerShape(5.dp))) {
        Box(
            Modifier.fillMaxWidth(fracao.toFloat().coerceIn(0f, 1f)).fillMaxHeight()
                .background(cor, RoundedCornerShape(5.dp))
        )
    }

@Composable
fun Tabela(cabecalho: List<String>, linhas: List<List<String>>) = Column {
    (listOf(cabecalho) + linhas).forEachIndexed { i, linha ->
        Row(Modifier.fillMaxWidth().background(if (i == 0) Color(0xFFE8EFFC) else Color.White).padding(vertical = 8.dp)) {
            linha.forEachIndexed { j, celula ->
                Text(
                    celula, Modifier.weight(if (j == 0) 0.7f else 1f).padding(horizontal = 2.dp), fontSize = 11.sp,
                    fontWeight = if (i == 0 || j == 0) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

/** Imagem remota (Coil) com ícone de reserva em carregamento, erro ou URL vazia (RF34). */
@Composable
fun FotoRemota(url: String, descricao: String, modifier: Modifier, reserva: ImageVector = Icons.Default.Image) {
    val icone: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Icon(reserva, "Imagem indisponível", Modifier.size(40.dp), tint = Cinza)
        }
    }
    SubcomposeAsyncImage(
        model = url.ifBlank { null }, contentDescription = descricao, modifier = modifier,
        contentScale = ContentScale.Fit, loading = { icone() }, error = { icone() }
    )
}
