package com.ufu.comparaai.model

data class Criterio(
    val id: String = "",
    val categoriaId: String = "",
    val ordem: Int = 0,
    val codigo: String = "",
    val nome: String = "",
    val descricao: String = "",
    val tipo: TipoCriterio = TipoCriterio.BENEFICIO,
    val unidade: String = "",
    val minimo: Double? = null,
    val maximo: Double? = null
) {
    fun isEscalaNota1a10(): Boolean {
        return unidade.contains("1-10", ignoreCase = true) ||
                (minimo == 1.0 && maximo == 10.0)
    }
}