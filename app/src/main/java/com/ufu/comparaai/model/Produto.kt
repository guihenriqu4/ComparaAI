package com.ufu.comparaai.model

data class Produto(
    val id: String = "",
    val categoriaId: String = "",
    val nome: String = "",
    val perfil: String = "",
    val modelo: String = "",
    val fabricante: String = "",
    val fotoUrl: String = "",
    val caracteristicas: Map<String, String> = emptyMap()
)