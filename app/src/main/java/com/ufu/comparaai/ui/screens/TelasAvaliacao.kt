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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.KeyboardType
import com.ufu.comparaai.model.LadoPreferido
import com.ufu.comparaai.model.TipoCriterio
import java.util.Locale

private fun formatarRc4Casas(valor: Double): String =
    String.format(Locale.forLanguageTag("pt-BR"), "%.4f", valor)

@Composable
fun T05ComparacaoAhpScreen(
    uiState: AvaliacaoUiState,
    onVoltar: () -> Unit,
    onAtualizar: (indice: Int, preferido: LadoPreferido, intensidade: Int) -> Unit,
    onExemplo: () -> Unit,
    onAvancar: () -> Unit
) {
    val res = uiState.resultadoAhp
    val nome = { id: String -> uiState.criterios.find { it.id == id }?.nome ?: id }
    TelaBase("Comparação dos critérios", onVoltar, rodape = {
        val msg = uiState.mensagemAhp
        if (msg != null && res != null) {
            Cartao(cor = Color(0xFFFFECEA), borda = Vermelho) {
                Legenda(
                    "Comparações inconsistentes: RC = ${formatarRc4Casas(res.rc)} (limite aceitável < 0,1000). Revise os julgamentos para continuar.",
                    Vermelho
                )
            }
        } else if (msg != null) {
            Cartao(cor = Color(0xFFFFECEA), borda = Vermelho) { Legenda(msg, Vermelho) }
        } else if (res != null) {
            Legenda("RC = ${formatarRc4Casas(res.rc)} (consistente · limite < 0,1000)", Color(0xFF1B6B3A))
        }
        BotaoSecundario("Revisar com exemplo consistente", onExemplo)
        BotaoPrimario("Avançar", onAvancar, res != null && res.consistente && res.rc <= LIMITE_RC && msg == null)
    }) {
        Legenda("Passo 1 de 3 · 10 comparações", Azul)
        Cartao(cor = Color(0xFFF0F4FF), borda = Azul) {
            Text(
                "O que é a Razão de Consistência (RC)?",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Azul
            )
            Legenda(
                "O RC verifica se suas comparações têm coerência lógica entre si (ex.: se A > B e B > C, espera-se A > C). " +
                        "O valor precisa ser menor que 0,1000 (10%) para liberar o avanço."
            )
        }
        uiState.comparacoesAhp.forEachIndexed { i, c ->
            Cartao {
                Text("${i + 1}/10 · A: ${nome(c.criterioAId)}\nB: ${nome(c.criterioBId)}", fontWeight = FontWeight.SemiBold)
                Legenda("Critério favorecido")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LadoPreferido.entries.forEach { lado ->
                        val texto = if (lado == LadoPreferido.IGUAL) "Igual" else lado.name
                        val acao = { onAtualizar(i, lado, if (lado == LadoPreferido.IGUAL) 1 else maxOf(2, c.intensidade)) }
                        val m = Modifier.weight(1f)
                        if (c.preferido == lado) Button(acao, m) { Text(texto) } else OutlinedButton(acao, m) { Text(texto) }
                    }
                }
                val editavel = c.preferido != LadoPreferido.IGUAL
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Intensidade", Modifier.weight(1f))
                    OutlinedButton({ onAtualizar(i, c.preferido, c.intensidade - 1) }, enabled = editavel && c.intensidade > 1) { Text("-") }
                    Text("${c.intensidade}", fontWeight = FontWeight.Bold)
                    OutlinedButton({ onAtualizar(i, c.preferido, c.intensidade + 1) }, enabled = editavel && c.intensidade < 9) { Text("+") }
                }
                Legenda(
                    when (c.preferido) {
                        LadoPreferido.A -> "${nome(c.criterioAId)} favorecido · intensidade ${c.intensidade}"
                        LadoPreferido.B -> "${nome(c.criterioBId)} favorecido · intensidade ${c.intensidade}"
                        LadoPreferido.IGUAL -> "Critérios com a mesma importância"
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun T06AvaliacaoProdutosScreen(
    uiState: AvaliacaoUiState,
    onVoltar: () -> Unit,
    onValor: (produtoId: String, criterioId: String, texto: String) -> Unit,
    onExemplo: () -> Unit,
    onAvancar: () -> Unit
) {
    val produtos = uiState.produtos
    var aba by rememberSaveable { mutableIntStateOf(0) }
    val idx = aba.coerceIn(0, (produtos.size - 1).coerceAtLeast(0))
    val invalido = { pid: String ->
        uiState.criterios.any { c ->
            val k = pid to c.id
            uiState.errosValores.containsKey(k) || uiState.valoresEditados[k].isNullOrBlank()
        }
    }
    val produto = produtos.getOrNull(idx)
    val ultimo = idx >= produtos.size - 1
    TelaBase("Avaliação dos produtos", onVoltar, rodape = {
        BotaoSecundario("Preencher exemplo válido", onExemplo)
        if (!ultimo) BotaoPrimario("Próximo produto", { aba = idx + 1 }, produto != null && !invalido(produto.id))
        else BotaoPrimario("Ver resumo", onAvancar, produtos.isNotEmpty() && produtos.none { invalido(it.id) })
    }) {
        Legenda("Passo 2 de 3 · Produto ${idx + 1} de ${produtos.size}", Azul)
        if (produtos.isNotEmpty()) PrimaryTabRow(selectedTabIndex = idx) {
            produtos.forEachIndexed { i, _ ->
                Tab(selected = i == idx, onClick = { aba = i }, text = { Text("${'A' + i}") })
            }
        }
        if (produto != null) {
            Titulo(produto.nome)
            uiState.criterios.forEach { c ->
                val chave = produto.id to c.id
                val tipo = if (c.tipo == TipoCriterio.CUSTO) "custo" else "benefício"
                OutlinedTextField(
                    value = uiState.valoresEditados[chave].orEmpty(),
                    onValueChange = { onValor(produto.id, c.id, it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(c.nome) },
                    suffix = { Text(c.unidade) },
                    isError = uiState.errosValores.containsKey(chave),
                    supportingText = {
                        Text(uiState.errosValores[chave] ?: uiState.alertasValores[chave] ?: "Critério de $tipo")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun T07ResumoScreen(uiState: AvaliacaoUiState, onVoltar: () -> Unit, onProcessar: () -> Unit) {
    val res = uiState.resultadoAhp
    TelaBase("Resumo e confirmação", onVoltar, rodape = {
        BotaoSecundario("Voltar e revisar", onVoltar)
        BotaoPrimario("Processar TOPSIS", onProcessar, res?.consistente == true && uiState.errosValores.isEmpty())
    }) {
        Legenda("Passo 3 de 3 · Confirme os dados", Azul)
        Cartao {
            Titulo(uiState.categoriaSelecionada?.nome.orEmpty())
            Legenda("${uiState.produtos.size} produtos · ${uiState.criterios.size} critérios")
        }
        Cartao {
            Titulo("Pesos AHP · RC = ${res?.rc?.let { formatarRc4Casas(it) } ?: "-"}")
            uiState.criterios.forEachIndexed { i, c ->
                val peso = res?.pesos?.getOrNull(i) ?: 0.0
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${c.codigo} · ${c.nome}", Modifier.weight(1.4f), fontSize = 13.sp)
                    Barra(peso, Modifier.weight(1f))
                    Legenda("${(peso * 100).br(2)}%", Azul)
                }
            }
        }
        Cartao {
            Titulo("Matriz de decisão")
            Tabela(
                listOf("Prod.") + uiState.criterios.map { "${it.codigo}\n${it.unidade}" },
                uiState.produtos.mapIndexed { i, p ->
                    listOf("${'A' + i}") + uiState.criterios.map { c -> uiState.valoresEditados[p.id to c.id].orEmpty() }
                }
            )
            uiState.produtos.forEachIndexed { i, p -> Legenda("${'A' + i}: ${p.nome}") }
        }
    }
}