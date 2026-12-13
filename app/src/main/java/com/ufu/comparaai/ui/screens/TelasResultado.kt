package com.ufu.comparaai.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufu.comparaai.ui.AvaliacaoUiState
import com.ufu.comparaai.model.TipoCriterio

private val Dourado = Color(0xFFB57920)

@Composable
fun T08RankingScreen(
    uiState: AvaliacaoUiState,
    onVoltar: () -> Unit,
    onDetalhesProduto: (String) -> Unit,
    onDetalhamento: () -> Unit,
    onNovaAvaliacao: () -> Unit
) {
    val ranking = uiState.resultadoTopsis?.resultados?.sortedBy { it.posicao }.orEmpty()
    val primeiro = ranking.firstOrNull()
    val produto = { id: String -> uiState.produtos.find { it.id == id } }
    TelaBase("Resultado e ranking", onVoltar) {
        Titulo(uiState.categoriaSelecionada?.nome.orEmpty())
        if (primeiro != null) Cartao(
            Modifier.clickable { onDetalhesProduto(primeiro.produtoId) },
            cor = Color(0xFFFFF4D9), borda = Dourado
        ) {
            val p = produto(primeiro.produtoId)
            Legenda("1º lugar · Melhor pontuação", Color(0xFF85560F))
            Text(p?.nome ?: primeiro.produtoId, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            if (p != null) Legenda("${p.fabricante} · ${p.modelo}")
            Text("CCi ${primeiro.cc.br()}", fontSize = 24.sp, color = Azul, fontWeight = FontWeight.Bold)
            Text("d+ = ${primeiro.dMais.br()}    d- = ${primeiro.dMenos.br()}")
        }
        Titulo("Demais posições")
        ranking.drop(1).forEach { r ->
            Cartao(Modifier.clickable { onDetalhesProduto(r.produtoId) }) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("${r.posicao}º  ${produto(r.produtoId)?.nome ?: r.produtoId}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Text("CCi ${r.cc.br()}", color = Azul)
                }
                Legenda("d+ = ${r.dMais.br()}    d- = ${r.dMenos.br()}")
            }
        }
        Cartao(cor = Color(0xFFF4F6FA), borda = Borda) {
            Text("Como interpretar os indicadores", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Legenda("• CCi (0 a 1): pontuação final de proximidade com a escolha ideal — quanto maior, melhor.")
            Legenda("• d+: distância do produto até o melhor cenário possível — quanto menor, melhor.")
            Legenda("• d-: distância do produto até o pior cenário possível — quanto maior, melhor.")
        }
        BotaoPrimario("Ver detalhes do produto", { primeiro?.let { onDetalhesProduto(it.produtoId) } }, primeiro != null)
        BotaoSecundario("Detalhamento dos resultados", onDetalhamento)
        BotaoSecundario("Nova avaliação", onNovaAvaliacao)
    }
}

@Composable
fun T09DetalhamentoScreen(uiState: AvaliacaoUiState, onVoltar: () -> Unit) {
    val r = uiState.resultadoTopsis
    TelaBase("Detalhamento dos resultados", onVoltar, rodape = { BotaoSecundario("Voltar ao ranking", onVoltar) }) {
        if (r == null) {
            Legenda("Nenhum resultado calculado.")
            return@TelaBase
        }
        Cartao {
            Titulo("Proximidade da solução ideal")
            r.resultados.sortedBy { it.posicao }.forEachIndexed { i, x ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiState.produtos.find { it.id == x.produtoId }?.nome ?: x.produtoId, Modifier.weight(1f), fontSize = 13.sp)
                    Barra(x.cc, Modifier.weight(1.5f), if (i == 0) Dourado else Azul)
                    Legenda(x.cc.br(), Azul)
                }
            }
        }
        Cartao {
            Titulo("Matriz normalizada ponderada")
            val cab = listOf("Prod.") + uiState.criterios.map { it.codigo + if (it.tipo == TipoCriterio.CUSTO) " ↓" else " ↑" }
            val linhas = r.matrizPonderada.mapIndexed { i, l -> listOf("${'A' + i}") + l.map { it.br() } }
            Tabela(
                cab,
                linhas + listOf(listOf("A+") + r.idealPositivo.map { it.br() }, listOf("A-") + r.idealNegativo.map { it.br() })
            )
            uiState.criterios.forEach { Legenda("${it.codigo}: ${it.nome}") }
        }
        Legenda("CCi = d- / (d+ + d-). A+: ideal positivo. A-: ideal negativo. ↑ benefício, ↓ custo.")
    }
}