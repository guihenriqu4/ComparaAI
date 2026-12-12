package com.ufu.comparaai.engine

import com.ufu.comparaai.model.ResultadoProduto
import com.ufu.comparaai.model.ResultadoTopsis
import com.ufu.comparaai.model.TipoCriterio
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Motor TOPSIS (Technique for Order Preference by Similarity to Ideal Solution).
 *
 * As linhas da matriz e os itens de [produtoIds] precisam estar na mesma
 * ordem. O ViewModel passa os IDs junto com os dados, permitindo rastrear cada
 * alternativa sem o motor depender do repositório.
 */
class TopsisEngine {

    companion object {
        private const val QUANTIDADE_PRODUTOS = 4
        private const val QUANTIDADE_CRITERIOS = 5
        private const val TOLERANCIA_SOMA_PESOS = 1e-6
    }

    /** Calcula matrizes intermediárias, ideais, distâncias e ranking TOPSIS. */
    fun calcularTOPSIS(
        matrizDecisao: Array<DoubleArray>,
        pesos: DoubleArray,
        tipos: Array<TipoCriterio>,
        produtoIds: Array<String>
    ): ResultadoTopsis {
        validarEntradas(matrizDecisao, pesos, tipos, produtoIds)

        // Normalização vetorial por coluna: r_ij = x_ij / sqrt(sum(x_kj^2)).
        val normasColunas = DoubleArray(QUANTIDADE_CRITERIOS) { j ->
            sqrt((0 until QUANTIDADE_PRODUTOS).sumOf { i -> matrizDecisao[i][j].pow(2) })
        }
        val matrizNormalizada = Array(QUANTIDADE_PRODUTOS) { i ->
            DoubleArray(QUANTIDADE_CRITERIOS) { j -> matrizDecisao[i][j] / normasColunas[j] }
        }

        // Ponderação v_ij = w_j * r_ij. Os valores continuam em Double sem
        // arredondamento intermediário.
        val matrizPonderada = Array(QUANTIDADE_PRODUTOS) { i ->
            DoubleArray(QUANTIDADE_CRITERIOS) { j -> matrizNormalizada[i][j] * pesos[j] }
        }

        // O ideal positivo favorece valores altos em BENEFICIO e baixos em
        // CUSTO; o ideal negativo usa os extremos opostos.
        val idealPositivo = DoubleArray(QUANTIDADE_CRITERIOS) { j ->
            val coluna = (0 until QUANTIDADE_PRODUTOS).map { i -> matrizPonderada[i][j] }
            if (tipos[j] == TipoCriterio.BENEFICIO) coluna.max() else coluna.min()
        }
        val idealNegativo = DoubleArray(QUANTIDADE_CRITERIOS) { j ->
            val coluna = (0 until QUANTIDADE_PRODUTOS).map { i -> matrizPonderada[i][j] }
            if (tipos[j] == TipoCriterio.BENEFICIO) coluna.min() else coluna.max()
        }

        // Calcula distâncias euclidianas aos ideais e o coeficiente de
        // proximidade relativa de cada produto.
        val resultadosSemPosicao = (0 until QUANTIDADE_PRODUTOS).map { i ->
            val dMais = sqrt((0 until QUANTIDADE_CRITERIOS).sumOf { j ->
                (matrizPonderada[i][j] - idealPositivo[j]).pow(2)
            })
            val dMenos = sqrt((0 until QUANTIDADE_CRITERIOS).sumOf { j ->
                (matrizPonderada[i][j] - idealNegativo[j]).pow(2)
            })

            // Se todos os produtos forem idênticos, d+ + d- = 0. O CC neutro
            // de 0,5 evita NaN e representa que nenhum produto se distingue.
            val denominador = dMais + dMenos
            val cc = if (denominador == 0.0) 0.5 else dMenos / denominador

            ResultadoProduto(
                produtoId = produtoIds[i],
                dMais = dMais,
                dMenos = dMenos,
                cc = cc,
                posicao = 0 // A posição final depende da ordenação do ranking.
            )
        }

        // Ordena por CC decrescente. O índice original desempata para manter
        // resultado determinístico e estável.
        val ranking = resultadosSemPosicao
            .withIndex()
            .sortedWith(compareByDescending<IndexedValue<ResultadoProduto>> { it.value.cc }.thenBy { it.index })
            .mapIndexed { indice, item -> item.value.copy(posicao = indice + 1) }

        return ResultadoTopsis(
            matrizNormalizada = matrizNormalizada,
            matrizPonderada = matrizPonderada,
            idealPositivo = idealPositivo,
            idealNegativo = idealNegativo,
            resultados = ranking
        )
    }

    /** Valida as dimensões e os invariantes dos dados antes de calcular. */
    private fun validarEntradas(
        matriz: Array<DoubleArray>,
        pesos: DoubleArray,
        tipos: Array<TipoCriterio>,
        produtoIds: Array<String>
    ) {
        require(matriz.size == QUANTIDADE_PRODUTOS) {
            "A matriz de decisão deve ter exatamente 4 produtos (linhas)."
        }
        require(matriz.all { it.size == QUANTIDADE_CRITERIOS }) {
            "Cada produto deve ter exatamente 5 critérios (colunas)."
        }
        require(matriz.all { linha -> linha.all { it.isFinite() && it > 0.0 } }) {
            "A matriz de decisão deve conter apenas valores finitos e maiores que zero."
        }
        require(pesos.size == QUANTIDADE_CRITERIOS) {
            "O vetor de pesos deve conter exatamente 5 valores."
        }
        require(pesos.all { it.isFinite() && it > 0.0 }) {
            "Todos os pesos devem ser finitos e maiores que zero."
        }
        require(abs(pesos.sum() - 1.0) <= TOLERANCIA_SOMA_PESOS) {
            "A soma dos pesos AHP deve ser igual a 1 (tolerância 1e-6)."
        }
        require(tipos.size == QUANTIDADE_CRITERIOS) {
            "O vetor de tipos deve conter exatamente 5 critérios."
        }
        require(produtoIds.size == QUANTIDADE_PRODUTOS) {
            "Deve ser informado um ID para cada um dos 4 produtos."
        }
        require(produtoIds.all { it.isNotBlank() } && produtoIds.toSet().size == produtoIds.size) {
            "Os IDs dos produtos devem ser não vazios e únicos."
        }

        for (j in 0 until QUANTIDADE_CRITERIOS) {
            val norma = sqrt((0 until QUANTIDADE_PRODUTOS).sumOf { i -> matriz[i][j].pow(2) })
            require(norma.isFinite() && norma > 0.0) {
                "A coluna ${j + 1} não pode ter norma zero ou não finita."
            }
        }
    }
}
