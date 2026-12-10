package com.ufu.comparaai.model

data class ValorProduto(
    val produtoId: String = "",
    val criterioId: String = "",
    val valor: Double = 0.0,
    val fonte: String = "",
    val dataColeta: String = ""
)