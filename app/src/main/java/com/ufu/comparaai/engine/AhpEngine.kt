package com.ufu.comparaai.engine

import com.ufu.comparaai.model.ResultadoAhp
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.exp

/**
 * Motor AHP (Analytic Hierarchy Process) para os cinco critérios do Compara.ai.
 *
 * Esta classe não depende de Android, Compose ou Firebase. A matriz recebida
 * deve ser recíproca e ter diagonal unitária; o ViewModel monta essa estrutura
 * a partir das dez comparações pareadas.
 */
class AhpEngine {

    companion object {
        private const val QUANTIDADE_CRITERIOS = 5
        private const val INDICE_ALEATORIO = 1.12
        private const val LIMITE_CONSISTENCIA = 0.10
        private const val TOLERANCIA_MATRIZ = 1e-9
        private const val TOLERANCIA_CONSISTENCIA = 1e-12
    }

    /** Calcula os pesos pela média geométrica das linhas e a consistência AHP. */
    fun calcularAHP(matrizComparacao: Array<DoubleArray>): ResultadoAhp {
        validarMatriz(matrizComparacao)

        // O cálculo em logaritmos reduz o risco de overflow/underflow ao
        // multiplicar os cinco valores de cada linha.
        val mediasGeometricas = DoubleArray(QUANTIDADE_CRITERIOS) { i ->
            exp(matrizComparacao[i].sumOf { ln(it) } / QUANTIDADE_CRITERIOS)
        }
        val somaMedias = mediasGeometricas.sum()
        val pesos = DoubleArray(QUANTIDADE_CRITERIOS) { i -> mediasGeometricas[i] / somaMedias }

        // Aw é o produto da matriz pelo vetor de pesos. lambdaMax é a média
        // dos quocientes (Aw)i / wi, conforme o relatório da Etapa 1.
        val lambdaMax = (0 until QUANTIDADE_CRITERIOS).sumOf { i ->
            val aw = (0 until QUANTIDADE_CRITERIOS).sumOf { j ->
                matrizComparacao[i][j] * pesos[j]
            }
            aw / pesos[i]
        } / QUANTIDADE_CRITERIOS

        // Para matrizes perfeitamente consistentes, Double pode produzir um
        // IC de -1e-16. Como o índice teórico não é negativo, limitamos a zero
        // somente esse ruído numérico.
        val ic = ((lambdaMax - QUANTIDADE_CRITERIOS) / (QUANTIDADE_CRITERIOS - 1))
            .coerceAtLeast(0.0)
        val rc = ic / INDICE_ALEATORIO

        return ResultadoAhp(
            pesos = pesos,
            lambdaMax = lambdaMax,
            ic = ic,
            ir = INDICE_ALEATORIO,
            rc = rc,
            consistente = rc <= LIMITE_CONSISTENCIA + TOLERANCIA_CONSISTENCIA
        )
    }

    /** Valida dimensões, positividade, diagonal unitária e reciprocidade (RD02). */
    private fun validarMatriz(matriz: Array<DoubleArray>) {
        require(matriz.size == QUANTIDADE_CRITERIOS) {
            "A matriz AHP deve ter exatamente 5 linhas."
        }
        require(matriz.all { it.size == QUANTIDADE_CRITERIOS }) {
            "Cada linha da matriz AHP deve ter exatamente 5 valores."
        }
        require(matriz.all { linha -> linha.all { it.isFinite() && it > 0.0 } }) {
            "A matriz AHP deve conter apenas valores finitos e maiores que zero."
        }

        for (i in 0 until QUANTIDADE_CRITERIOS) {
            require(abs(matriz[i][i] - 1.0) <= TOLERANCIA_MATRIZ) {
                "A diagonal da matriz AHP deve ser igual a 1."
            }
            for (j in i + 1 until QUANTIDADE_CRITERIOS) {
                require(abs(matriz[i][j] * matriz[j][i] - 1.0) <= TOLERANCIA_MATRIZ) {
                    "A matriz AHP deve ser recíproca: a[i][j] * a[j][i] deve ser 1."
                }
            }
        }
    }
}
