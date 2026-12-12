package com.ufu.comparaai.engine

import com.ufu.comparaai.model.TipoCriterio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class AhpEngineTest {
    private val engine = AhpEngine()

    @Test
    fun calculaPesosEConsistenciaDoExemploDoRelatorio() {
        val resultado = engine.calcularAHP(matrizExemploAHP())

        assertArrayEqualsComTolerancia(
            doubleArrayOf(0.4631, 0.1953, 0.1953, 0.0732, 0.0732),
            resultado.pesos,
            1e-4
        )
        assertEquals(5.0555, resultado.lambdaMax, 1e-4)
        assertEquals(0.0139, resultado.ic, 1e-4)
        assertEquals(1.12, resultado.ir, 1e-12)
        assertEquals(0.0124, resultado.rc, 1e-4)
        assertTrue(resultado.consistente)
    }

    @Test
    fun comparacoesTodasIguaisProduzemPesosIguaisEConsistenciaPerfeita() {
        val matriz = Array(5) { DoubleArray(5) { 1.0 } }
        val resultado = engine.calcularAHP(matriz)

        assertArrayEqualsComTolerancia(DoubleArray(5) { 0.2 }, resultado.pesos, 1e-12)
        assertEquals(5.0, resultado.lambdaMax, 1e-12)
        assertEquals(0.0, resultado.ic, 0.0)
        assertEquals(0.0, resultado.rc, 0.0)
        assertTrue(resultado.consistente)
    }

    @Test
    fun matrizInconsistenteUltrapassaLimiteDeConsistencia() {
        val matriz = matrizExemploAHP()
        matriz[0][1] = 9.0
        matriz[1][0] = 1.0 / 9.0
        matriz[1][2] = 9.0
        matriz[2][1] = 1.0 / 9.0
        matriz[0][2] = 1.0 / 9.0
        matriz[2][0] = 9.0

        val resultado = engine.calcularAHP(matriz)

        assertTrue(resultado.rc > 0.10)
        assertFalse(resultado.consistente)
    }

    @Test
    fun rejeitaMatrizAHPComDimensaoIncorreta() {
        val erro = runCatching { engine.calcularAHP(Array(4) { DoubleArray(5) { 1.0 } }) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test
    fun rejeitaMatrizAHPQueNaoSejaReciproca() {
        val matriz = matrizExemploAHP().also { it[0][1] = 4.0 }
        val erro = runCatching { engine.calcularAHP(matriz) }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    private fun matrizExemploAHP() = arrayOf(
        doubleArrayOf(1.0, 3.0, 3.0, 5.0, 5.0),
        doubleArrayOf(1.0 / 3.0, 1.0, 1.0, 3.0, 3.0),
        doubleArrayOf(1.0 / 3.0, 1.0, 1.0, 3.0, 3.0),
        doubleArrayOf(1.0 / 5.0, 1.0 / 3.0, 1.0 / 3.0, 1.0, 1.0),
        doubleArrayOf(1.0 / 5.0, 1.0 / 3.0, 1.0 / 3.0, 1.0, 1.0)
    )
}

class TopsisEngineTest {
    private val engine = TopsisEngine()
    // Usa os pesos completos calculados pelo AHP; os quatro decimais publicados
    // no relatório somam 1,0001 devido ao arredondamento de apresentação.
    private val pesos = AhpEngine().calcularAHP(matrizComparacaoAHP()).pesos
    private val tipos = arrayOf(
        TipoCriterio.BENEFICIO,
        TipoCriterio.CUSTO,
        TipoCriterio.BENEFICIO,
        TipoCriterio.CUSTO,
        TipoCriterio.BENEFICIO
    )
    private val ids = arrayOf("nb_p1", "nb_p2", "nb_p3", "nb_p4")

    @Test
    fun calculaResultadoTOPSISERetemMatrizNaOrdemDeEntrada() {
        val resultado = engine.calcularTOPSIS(matrizDecisaoExemplo(), pesos, tipos, ids)

        // Com os dados brutos e pesos de precisão completa, a conta reproduz
        // os CC da Tabela 8. A análise prévia anexada dizia que não era
        // reproduzível, mas a conferência direta confirma os valores publicados.
        assertEquals(4, resultado.matrizNormalizada.size)
        assertEquals(5, resultado.matrizNormalizada[0].size)
        assertEquals(4, resultado.matrizPonderada.size)
        assertEquals(5, resultado.idealPositivo.size)
        assertEquals(5, resultado.idealNegativo.size)
        val normaDesempenho = kotlin.math.sqrt(9500.0.pow(2) + 8200.0.pow(2) + 6500.0.pow(2) + 7000.0.pow(2))
        assertEquals(9500.0 / normaDesempenho, resultado.matrizNormalizada[0][0], 1e-12)
        assertEquals((9500.0 / normaDesempenho) * pesos[0], resultado.matrizPonderada[0][0], 1e-12)
        assertEquals(ids.toSet(), resultado.resultados.map { it.produtoId }.toSet())
        assertEquals(listOf(1, 2, 3, 4), resultado.resultados.map { it.posicao })
        assertTrue(resultado.resultados.zipWithNext().all { (a, b) -> a.cc >= b.cc })
        assertEquals(listOf("nb_p2", "nb_p1", "nb_p4", "nb_p3"), resultado.resultados.map { it.produtoId })
        assertEquals(0.6111, resultado.resultados[0].cc, 1e-4)
        assertEquals(0.4885, resultado.resultados[1].cc, 1e-4)
        assertEquals(0.4108, resultado.resultados[2].cc, 1e-4)
        assertEquals(0.4060, resultado.resultados[3].cc, 1e-4)
    }

    @Test
    fun beneficioECustoIdentificamAlternativaDominante() {
        val matriz = arrayOf(
            doubleArrayOf(10.0, 1.0, 10.0, 1.0, 10.0),
            doubleArrayOf(8.0, 2.0, 8.0, 2.0, 8.0),
            doubleArrayOf(6.0, 3.0, 6.0, 3.0, 6.0),
            doubleArrayOf(4.0, 4.0, 4.0, 4.0, 4.0)
        )
        val resultado = engine.calcularTOPSIS(matriz, DoubleArray(5) { 0.2 }, tipos, ids)

        assertEquals("nb_p1", resultado.resultados.first().produtoId)
        assertEquals(1.0, resultado.resultados.first().cc, 1e-12)
        assertEquals("nb_p4", resultado.resultados.last().produtoId)
        assertEquals(0.0, resultado.resultados.last().cc, 1e-12)
    }

    @Test
    fun mantemOrdemOriginalEmCasoDeEmpateEUsaIdsRecebidos() {
        val iguais = Array(4) { DoubleArray(5) { 7.0 } }
        val idsEmOutraOrdem = arrayOf("produto-x", "produto-y", "produto-z", "produto-w")
        val resultado = engine.calcularTOPSIS(iguais, DoubleArray(5) { 0.2 }, tipos, idsEmOutraOrdem)

        assertEquals(idsEmOutraOrdem.toList(), resultado.resultados.map { it.produtoId })
        assertTrue(resultado.resultados.all { it.cc == 0.5 })
        assertEquals(listOf(1, 2, 3, 4), resultado.resultados.map { it.posicao })
    }

    @Test
    fun rejeitaPesosQueNaoSomamUm() {
        val pesosInvalidos = doubleArrayOf(0.2, 0.2, 0.2, 0.2, 0.3)
        val erro = runCatching {
            engine.calcularTOPSIS(matrizDecisaoExemplo(), pesosInvalidos, tipos, ids)
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test
    fun rejeitaQuantidadeDeIdsIncompativelComMatriz() {
        val erro = runCatching {
            engine.calcularTOPSIS(matrizDecisaoExemplo(), pesos, tipos, arrayOf("somente-um-id"))
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    @Test
    fun rejeitaMatrizComDimensoesDiferentesDeQuatroPorCinco() {
        val matrizInvalida = Array(3) { DoubleArray(5) { 1.0 } }
        val erro = runCatching {
            engine.calcularTOPSIS(matrizInvalida, pesos, tipos, ids)
        }.exceptionOrNull()
        assertTrue(erro is IllegalArgumentException)
    }

    private fun matrizDecisaoExemplo() = arrayOf(
        doubleArrayOf(9500.0, 7500.0, 6.0, 2.2, 9.0),
        doubleArrayOf(8200.0, 6200.0, 12.0, 1.2, 9.0),
        doubleArrayOf(6500.0, 3800.0, 8.0, 1.6, 7.0),
        doubleArrayOf(7000.0, 4800.0, 9.0, 2.0, 8.0)
    )

    private fun matrizComparacaoAHP() = arrayOf(
        doubleArrayOf(1.0, 3.0, 3.0, 5.0, 5.0),
        doubleArrayOf(1.0 / 3.0, 1.0, 1.0, 3.0, 3.0),
        doubleArrayOf(1.0 / 3.0, 1.0, 1.0, 3.0, 3.0),
        doubleArrayOf(1.0 / 5.0, 1.0 / 3.0, 1.0 / 3.0, 1.0, 1.0),
        doubleArrayOf(1.0 / 5.0, 1.0 / 3.0, 1.0 / 3.0, 1.0, 1.0)
    )
}

/** Assert por elemento para os vetores primitivos DoubleArray. */
private fun assertArrayEqualsComTolerancia(esperado: DoubleArray, atual: DoubleArray, tolerancia: Double) {
    assertEquals("Os tamanhos dos vetores diferem", esperado.size, atual.size)
    esperado.indices.forEach { i -> assertEquals("Índice $i", esperado[i], atual[i], tolerancia) }
}
