package com.ufu.comparaai.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufu.comparaai.R
import com.ufu.comparaai.ui.AvaliacaoUiState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay

@DrawableRes
private fun drawableProdutoPorId(produtoId: String): Int? = when (produtoId) {
    "nb_p1" -> R.drawable.nb_p1
    "nb_p2" -> R.drawable.nb_p2
    "nb_p3" -> R.drawable.nb_p3
    "nb_p4" -> R.drawable.nb_p4
    "sp_p1" -> R.drawable.sp_p1
    "sp_p2" -> R.drawable.sp_p2
    "sp_p3" -> R.drawable.sp_p3
    "sp_p4" -> R.drawable.sp_p4
    else -> null
}

@Composable
private fun FotoProduto(
    produtoId: String,
    fotoUrl: String,
    descricao: String,
    modifier: Modifier = Modifier
) {
    val resId = drawableProdutoPorId(produtoId)
    if (resId != null) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = descricao,
            modifier = modifier.clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit
        )
    } else {
        FotoRemota(fotoUrl, descricao, modifier)
    }
}

@Composable
fun T01SplashScreen(onTimeout: () -> Unit) {
    val aoTerminar by rememberUpdatedState(onTimeout)
    LaunchedEffect(Unit) { delay(1500); aoTerminar() }
    Column(
        Modifier.fillMaxSize().background(Azul).padding(24.dp),
        Arrangement.Center, Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.BarChart, null, Modifier.size(96.dp), tint = Color.White)
        Text("Compara.ai", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Avaliação comparativa AHP-TOPSIS", color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(48.dp))
        LinearProgressIndicator(color = Color.White, trackColor = Color.White.copy(alpha = 0.3f))
    }
}

@Composable
fun T02CategoriasScreen(uiState: AvaliacaoUiState, onCategoria: (String) -> Unit, onTentarNovamente: () -> Unit) =
    TelaBase("Escolha uma categoria") {
        Legenda("Compare produtos e encontre a melhor opção para suas prioridades.")
        if (uiState.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (uiState.usandoFallbackLocal) Legenda("Sem conexão com a base remota: usando dados locais.")
        uiState.erroMensagem?.let { erro ->
            Cartao(cor = Color(0xFFFFECEA), borda = Vermelho) {
                Legenda(erro, Vermelho)
                OutlinedButton(onTentarNovamente) { Text("Tentar novamente") }
            }
        }
        uiState.categorias.forEach { c ->
            Cartao(Modifier.clickable(enabled = !uiState.isLoading) { onCategoria(c.id) }) {
                FotoRemota(
                    c.imagemUrl, c.nome, Modifier.fillMaxWidth().height(72.dp),
                    if (c.nome.contains("Smartphone", ignoreCase = true)) Icons.Default.Smartphone else Icons.Default.Laptop
                )
                Titulo(c.nome)
                Legenda("4 produtos · 5 critérios")
            }
        }
    }

@Composable
fun T03ProdutosScreen(uiState: AvaliacaoUiState, onVoltar: () -> Unit, onDetalhes: (String) -> Unit, onIniciar: () -> Unit) =
    TelaBase("Produtos da categoria", onVoltar, rodape = {
        BotaoPrimario("Iniciar avaliação", onIniciar, uiState.produtos.isNotEmpty())
        Legenda("Compare os ${uiState.produtos.size} produtos desta categoria")
    }) {
        Titulo(uiState.categoriaSelecionada?.nome.orEmpty())
        uiState.produtos.forEach { p ->
            Cartao {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FotoProduto(p.id, p.fotoUrl, p.nome, Modifier.size(88.dp))
                    Column {
                        Titulo(p.nome)
                        Legenda("${p.fabricante} · ${p.modelo}")
                        OutlinedButton({ onDetalhes(p.id) }) { Text("Detalhes") }
                    }
                }
            }
        }
    }

@Composable
fun T04DetalhesProdutoScreen(uiState: AvaliacaoUiState, produtoId: String?, onVoltar: () -> Unit) =
    TelaBase("Detalhes do produto", onVoltar, rodape = { BotaoSecundario("Voltar", onVoltar) }) {
        val p = uiState.produtos.find { it.id == produtoId }
        if (p == null) {
            Legenda("Produto não encontrado.")
        } else {
            Cartao { FotoProduto(p.id, p.fotoUrl, p.nome, Modifier.fillMaxWidth().height(180.dp)) }
            Text(p.nome, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
            Text(p.modelo)
            Legenda("Fabricante: ${p.fabricante}")
            Cartao {
                Titulo("Ficha técnica")
                p.caracteristicas.forEach { (nome, valor) ->
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                        Text(nome, Modifier.weight(1f), color = Cinza, fontSize = 13.sp)
                        Text(valor, Modifier.weight(1.5f), textAlign = TextAlign.End, fontSize = 13.sp)
                    }
                    HorizontalDivider(color = Borda)
                }
            }
        }
    }