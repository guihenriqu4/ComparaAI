package com.ufu.comparaai.data

import com.ufu.comparaai.model.CategoriaCompleta
import com.ufu.comparaai.model.ComparacaoPareada
import com.ufu.comparaai.model.Criterio
import com.ufu.comparaai.model.LadoPreferido
import com.ufu.comparaai.model.ResultadoAhp
import com.ufu.comparaai.model.TipoCriterio
import kotlin.math.abs

sealed class ResultadoValidacao {
    data class Valido(
        val valor: Double,
        val alertaFaixa: String? = null
    ) : ResultadoValidacao()

    data class Invalido(
        val mensagem: String
    ) : ResultadoValidacao()
}

object ValidadorAvaliacao {

    private const val TOLERANCIA_SOMA_PESOS = 1e-6
    const val LIMITE_RC_CONSISTENTE = 0.10

    /**
     * Converte texto numérico aceitando vírgula ("1,40") ou ponto ("1.40") decimal (RD05).
     * Retorna null se vazio, texto inválido ou não finito.
     */
    fun parseNumeroDecimal(entrada: String): Double? {
        val limpo = entrada.trim()
        if (limpo.isEmpty()) return null

        // Suporta formato brasileiro com milhar e vírgula (ex.: "6.000,00") ou decimal simples ("1,40" / "1.40")
        val normalizado = if (limpo.contains(",") && limpo.contains(".")) {
            if (limpo.lastIndexOf(",") > limpo.lastIndexOf(".")) {
                limpo.replace(".", "").replace(",", ".")
            } else {
                limpo.replace(",", "")
            }
        } else {
            limpo.replace(",", ".")
        }

        val numero = normalizado.toDoubleOrNull() ?: return null
        return if (numero.isFinite()) numero else null
    }

    /**
     * Valida a entrada de um critério para um produto (regras RD04, RD05, RD06, RD08 e RD11).
     */
    fun validarEntradaCriterio(entrada: String, criterio: Criterio): ResultadoValidacao {
        if (entrada.isBlank()) {
            return ResultadoValidacao.Invalido("Campo obrigatório. Informe um valor.")
        }

        val valor = parseNumeroDecimal(entrada)
            ?: return ResultadoValidacao.Invalido("Formato inválido. Use apenas números (ex.: 1,40 ou 1.40).")

        if (valor <= 0.0) {
            return ResultadoValidacao.Invalido("Informe um valor maior que zero.")
        }

        if (criterio.isEscalaNota1a10() && (valor < 1.0 || valor > 10.0)) {
            return ResultadoValidacao.Invalido("Informe uma nota entre 1 e 10.")
        }

        val alerta = verificarFaixaTipica(valor, criterio)
        return ResultadoValidacao.Valido(valor = valor, alertaFaixa = alerta)
    }

    /**
     * Verifica se o valor está fora da faixa esperada do critério (alerta não bloqueante - RD08).
     */
    fun verificarFaixaTipica(valor: Double, criterio: Criterio): String? {
        if (criterio.isEscalaNota1a10()) return null

        val min = criterio.minimo
        val max = criterio.maximo
        return when {
            min != null && valor < min ->
                "Valor abaixo da faixa típica (${formatarBr(min)} ${criterio.unidade})."
            max != null && valor > max ->
                "Valor acima da faixa típica (${formatarBr(max)} ${criterio.unidade})."
            else -> null
        }
    }

    /**
     * Valida se todas as 20 células (4 produtos x 5 critérios) estão preenchidas e válidas (RD04).
     */
    fun validarTodosValoresProdutos(
        entradas: Map<Pair<String, String>, String>,
        criterios: List<Criterio>,
        produtosIds: List<String>
    ): Map<Pair<String, String>, String> {
        val erros = mutableMapOf<Pair<String, String>, String>()
        for (produtoId in produtosIds) {
            for (criterio in criterios) {
                val chave = produtoId to criterio.id
                val texto = entradas[chave].orEmpty()
                val resultado = validarEntradaCriterio(texto, criterio)
                if (resultado is ResultadoValidacao.Invalido) {
                    erros[chave] = resultado.mensagem
                }
            }
        }
        return erros
    }

    /**
     * Valida uma comparação pareada da escala de Saaty (RD01).
     */
    fun validarComparacaoAhp(comparacao: ComparacaoPareada): String? {
        if (comparacao.criterioAId.isBlank() || comparacao.criterioBId.isBlank()) {
            return "Critérios inválidos na comparação."
        }
        if (comparacao.intensidade !in 1..9) {
            return "A intensidade deve estar entre 1 e 9 na escala de Saaty."
        }
        if (comparacao.preferido == LadoPreferido.IGUAL && comparacao.intensidade != 1) {
            return "Quando os critérios têm importância igual, a intensidade deve ser 1."
        }
        return null
    }

    /**
     * Valida consistência e integridade dos pesos retornados pelo AhpEngine (RD03 e RD07).
     */
    fun validarResultadoAhp(resultado: ResultadoAhp): String? {
        if (resultado.pesos.size != 5 || resultado.pesos.any { !it.isFinite() || it <= 0.0 }) {
            return "Os pesos AHP devem ser cinco valores estritamente positivos."
        }
        val soma = resultado.pesos.sum()
        if (abs(soma - 1.0) > TOLERANCIA_SOMA_PESOS) {
            return "A soma dos pesos AHP deve ser igual a 1."
        }
        if (!resultado.consistente || resultado.rc > LIMITE_RC_CONSISTENTE) {
            val rcFormatado = formatarBr(resultado.rc, casas = 2)
            return "Comparações inconsistentes. RC $rcFormatado é maior que 0,10. Revise os julgamentos para continuar."
        }
        return null
    }

    /**
     * Valida a integridade estrutural de uma categoria carregada do repositório (RD09 e RD10).
     */
    fun validarCategoriaCompleta(dados: CategoriaCompleta): Boolean {
        if (dados.criterios.size != 5 || dados.produtos.size != 4 || dados.valores.size != 20) {
            return false
        }
        val tiposValidos = dados.criterios.all {
            it.tipo == TipoCriterio.BENEFICIO || it.tipo == TipoCriterio.CUSTO
        }
        if (!tiposValidos) return false

        return dados.valores.all { it.valor.isFinite() && it.valor > 0.0 }
    }

    private fun formatarBr(valor: Double, casas: Int = 2): String {
        return String.format(java.util.Locale("pt", "BR"), "%.${casas}f", valor)
    }
}