package com.ufu.comparaai

import com.ufu.comparaai.data.DadosLocaisFallback
import com.ufu.comparaai.data.ResultadoValidacao
import com.ufu.comparaai.data.ValidadorAvaliacao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacaoDadosTest {

    @Test
    fun testarFallbackCompleto() {
        val notebooks = DadosLocaisFallback.obterCategoriaCompleta(DadosLocaisFallback.ID_NOTEBOOKS)!!
        assertEquals(5, notebooks.criterios.size)
        assertEquals(4, notebooks.produtos.size)
        assertEquals(20, notebooks.valores.size)
        assertTrue(ValidadorAvaliacao.validarCategoriaCompleta(notebooks))
    }

    @Test
    fun testarValidadorDecimalENota() {
        val criterioPeso = DadosLocaisFallback.criterios.first { it.id == "nb_c4" }
        val criterioNota = DadosLocaisFallback.criterios.first { it.id == "nb_c5" }

        assertTrue(ValidadorAvaliacao.validarEntradaCriterio("1,40", criterioPeso) is ResultadoValidacao.Valido)
        assertTrue(ValidadorAvaliacao.validarEntradaCriterio("1.40", criterioPeso) is ResultadoValidacao.Valido)
        assertTrue(ValidadorAvaliacao.validarEntradaCriterio("0", criterioPeso) is ResultadoValidacao.Invalido)
        assertTrue(ValidadorAvaliacao.validarEntradaCriterio("11", criterioNota) is ResultadoValidacao.Invalido)
    }
}