package com.ufu.comparaai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufu.comparaai.data.DecisionRepository
import com.ufu.comparaai.data.ValidadorAvaliacao
import com.ufu.comparaai.engine.AhpEngine
import com.ufu.comparaai.engine.TopsisEngine
import com.ufu.comparaai.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

// Estado unico da avaliacao mantido em memoria enquanto o usuario navega
data class AvaliacaoUiState(
    val isLoading: Boolean = false,
    val erroMensagem: String? = null,
    val usandoFallbackLocal: Boolean = false,
    val categorias: List<Categoria> = emptyList(),
    val categoriaSelecionada: Categoria? = null,
    val criterios: List<Criterio> = emptyList(),
    val produtos: List<Produto> = emptyList(),
    val valoresOriginais: List<ValorProduto> = emptyList(),
    val comparacoesAhp: List<ComparacaoPareada> = emptyList(),
    val resultadoAhp: ResultadoAhp? = null,
    val mensagemAhp: String? = null,
    val valoresEditados: Map<Pair<String, String>, String> = emptyMap(),
    val errosValores: Map<Pair<String, String>, String> = emptyMap(),
    val alertasValores: Map<Pair<String, String>, String> = emptyMap(),
    val resultadoTopsis: ResultadoTopsis? = null
)

class DecisionViewModel(
    private val repository: DecisionRepository = DecisionRepository(),
    private val ahpEngine: AhpEngine = AhpEngine(),
    private val topsisEngine: TopsisEngine = TopsisEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvaliacaoUiState())
    val uiState: StateFlow<AvaliacaoUiState> = _uiState.asStateFlow()

    init {
        inicializarDados()
    }

    // Garante os dados iniciais no Firestore caso o banco ainda esteja vazio
    private fun inicializarDados() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroMensagem = null) }
            repository.popularFirestoreSeVazio()
            carregarCategorias()
        }
    }

    fun carregarCategorias() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroMensagem = null) }
            repository.carregarCategorias()
                .onSuccess { lista ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categorias = lista,
                            usandoFallbackLocal = repository.usandoFallbackLocal
                        )
                    }
                }
                .onFailure { erro ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            erroMensagem = erro.message ?: "Erro ao carregar categorias."
                        )
                    }
                }
        }
    }

    // Carrega os 5 criterios, 4 produtos e 20 valores iniciais da categoria escolhida
    fun selecionarCategoria(categoriaId: String, onSucesso: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroMensagem = null) }
            repository.carregarCategoriaCompleta(categoriaId)
                .onSuccess { dados ->
                    val mapaInicial = dados.valores.associate { valorProd ->
                        (valorProd.produtoId to valorProd.criterioId) to formatarNumeroBr(valorProd.valor)
                    }
                    val pares = gerarParesIniciais(dados.criterios)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            usandoFallbackLocal = repository.usandoFallbackLocal,
                            categoriaSelecionada = dados.categoria,
                            criterios = dados.criterios,
                            produtos = dados.produtos,
                            valoresOriginais = dados.valores,
                            valoresEditados = mapaInicial,
                            errosValores = emptyMap(),
                            alertasValores = emptyMap(),
                            comparacoesAhp = pares,
                            resultadoAhp = null,
                            mensagemAhp = null,
                            resultadoTopsis = null
                        )
                    }
                    recalcularAhp()
                    onSucesso()
                }
                .onFailure { erro ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            erroMensagem = erro.message ?: "Falha ao carregar dados da categoria."
                        )
                    }
                }
        }
    }

    // Atualiza um julgamento da escala de Saaty e recalcula pesos e RC
    fun atualizarComparacaoAhp(indice: Int, preferido: LadoPreferido, intensidade: Int) {
        val lista = _uiState.value.comparacoesAhp.toMutableList()
        if (indice !in lista.indices) return

        val intensidadeAjustada = if (preferido == LadoPreferido.IGUAL) 1 else intensidade.coerceIn(1, 9)
        lista[indice] = lista[indice].copy(
            preferido = preferido,
            intensidade = intensidadeAjustada
        )
        _uiState.update { it.copy(comparacoesAhp = lista) }
        recalcularAhp()
    }

    // Preenche as 10 comparacoes com um exemplo consistente (RC <= 0,10) para testes rapidos
    fun aplicarExemploConsistenteAhp() {
        val criterios = _uiState.value.criterios
        if (criterios.size != 5) return

        val exemplo = listOf(
            ComparacaoPareada(criterios[0].id, criterios[1].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[0].id, criterios[2].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[0].id, criterios[3].id, 5, LadoPreferido.A),
            ComparacaoPareada(criterios[0].id, criterios[4].id, 5, LadoPreferido.A),
            ComparacaoPareada(criterios[1].id, criterios[2].id, 1, LadoPreferido.IGUAL),
            ComparacaoPareada(criterios[1].id, criterios[3].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[1].id, criterios[4].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[2].id, criterios[3].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[2].id, criterios[4].id, 3, LadoPreferido.A),
            ComparacaoPareada(criterios[3].id, criterios[4].id, 1, LadoPreferido.IGUAL)
        )
        _uiState.update { it.copy(comparacoesAhp = exemplo) }
        recalcularAhp()
    }

    private fun recalcularAhp() {
        val comparacoes = _uiState.value.comparacoesAhp
        if (comparacoes.size != 10) return

        val matriz5x5 = montarMatriz5x5(comparacoes)
        val res = ahpEngine.calcularAHP(matriz5x5)
        val msgErro = ValidadorAvaliacao.validarResultadoAhp(res)

        _uiState.update {
            it.copy(
                resultadoAhp = res,
                mensagemAhp = msgErro
            )
        }
    }

    // Valida em tempo real a edicao de qualquer um dos 20 valores dos produtos
    fun atualizarValorProduto(produtoId: String, criterioId: String, novoTexto: String) {
        val chave = produtoId to criterioId
        val novoMapa = _uiState.value.valoresEditados.toMutableMap().apply {
            put(chave, novoTexto)
        }
        val erros = ValidadorAvaliacao.validarTodosValoresProdutos(
            entradas = novoMapa,
            criterios = _uiState.value.criterios,
            produtosIds = _uiState.value.produtos.map { it.id }
        )
        _uiState.update {
            it.copy(
                valoresEditados = novoMapa,
                errosValores = erros
            )
        }
    }

    // Restaura os 20 valores coletados originalmente para a categoria
    fun restaurarValoresValidos() {
        val state = _uiState.value
        val mapaRestaurado = state.valoresOriginais.associate { valorProd ->
            (valorProd.produtoId to valorProd.criterioId) to formatarNumeroBr(valorProd.valor)
        }
        _uiState.update {
            it.copy(
                valoresEditados = mapaRestaurado,
                errosValores = emptyMap()
            )
        }
    }

    // Converte os inputs validados em matriz 4x5 e executa o ranking TOPSIS
    fun processarTopsis(onSucesso: () -> Unit) {
        val state = _uiState.value
        val ahp = state.resultadoAhp ?: return
        if (!ahp.consistente) return

        val erros = ValidadorAvaliacao.validarTodosValoresProdutos(
            entradas = state.valoresEditados,
            criterios = state.criterios,
            produtosIds = state.produtos.map { it.id }
        )
        if (erros.isNotEmpty()) {
            _uiState.update { it.copy(errosValores = erros) }
            return
        }

        val matriz4x5 = Array(4) { i ->
            val prod = state.produtos[i]
            DoubleArray(5) { j ->
                val crit = state.criterios[j]
                val raw = state.valoresEditados[prod.id to crit.id].orEmpty()
                ValidadorAvaliacao.parseNumeroDecimal(raw) ?: 0.0
            }
        }
        val tipos = state.criterios.map { it.tipo }.toTypedArray()
        // Mantém o vínculo entre cada linha da matriz e o produto de origem.
        val produtoIds = state.produtos.map { it.id }.toTypedArray()
        val resTopsis = topsisEngine.calcularTOPSIS(matriz4x5, ahp.pesos, tipos, produtoIds)

        _uiState.update { it.copy(resultadoTopsis = resTopsis) }
        onSucesso()
    }

    // Limpa os dados da avaliacao atual ao iniciar uma nova
    fun iniciarNovaAvaliacao() {
        _uiState.update {
            it.copy(
                categoriaSelecionada = null,
                criterios = emptyList(),
                produtos = emptyList(),
                valoresOriginais = emptyList(),
                comparacoesAhp = emptyList(),
                resultadoAhp = null,
                mensagemAhp = null,
                valoresEditados = emptyMap(),
                errosValores = emptyMap(),
                alertasValores = emptyMap(),
                resultadoTopsis = null
            )
        }
    }

    // Gera os 10 pares unicos entre os 5 criterios
    private fun gerarParesIniciais(criterios: List<Criterio>): List<ComparacaoPareada> {
        val lista = mutableListOf<ComparacaoPareada>()
        for (i in criterios.indices) {
            for (j in i + 1 until criterios.size) {
                lista.add(ComparacaoPareada(criterios[i].id, criterios[j].id, 1, LadoPreferido.IGUAL))
            }
        }
        return lista
    }

    // Monta a matriz reciproca 5x5 a partir das 10 comparacoes pareadas
    private fun montarMatriz5x5(comparacoes: List<ComparacaoPareada>): Array<DoubleArray> {
        val m = Array(5) { DoubleArray(5) { 1.0 } }
        var k = 0
        for (i in 0 until 5) {
            for (j in i + 1 until 5) {
                val comp = comparacoes[k++]
                val valor = when (comp.preferido) {
                    LadoPreferido.IGUAL -> 1.0
                    LadoPreferido.A -> comp.intensidade.toDouble()
                    LadoPreferido.B -> 1.0 / comp.intensidade.toDouble()
                }
                m[i][j] = valor
                m[j][i] = 1.0 / valor
            }
        }
        return m
    }

    private fun formatarNumeroBr(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            String.format(Locale("pt", "BR"), "%.0f", valor)
        } else {
            String.format(Locale("pt", "BR"), "%.2f", valor)
        }
    }
}
