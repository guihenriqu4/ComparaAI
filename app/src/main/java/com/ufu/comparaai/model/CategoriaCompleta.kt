package com.ufu.comparaai.model

data class CategoriaCompleta(
    val categoria: Categoria,
    val criterios: List<Criterio>,
    val produtos: List<Produto>,
    val valores: List<ValorProduto>
) {
    fun obterValor(produtoId: String, criterioId: String): ValorProduto? {
        return valores.find { it.produtoId == produtoId && it.criterioId == criterioId }
    }

    /**
     * Monta a matriz de decisão 4x5 (produtos x critérios ordenados) para o TopsisEngine.
     */
    fun montarMatrizDecisao(): Array<DoubleArray> {
        val criteriosOrdenados = criterios.sortedBy { it.ordem }
        return Array(produtos.size) { i ->
            val produto = produtos[i]
            DoubleArray(criteriosOrdenados.size) { j ->
                val criterio = criteriosOrdenados[j]
                obterValor(produto.id, criterio.id)?.valor ?: 0.0
            }
        }
    }
}