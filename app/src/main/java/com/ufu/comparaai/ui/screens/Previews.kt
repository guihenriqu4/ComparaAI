package com.ufu.comparaai.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ufu.comparaai.data.DadosLocaisFallback
import com.ufu.comparaai.ui.AvaliacaoUiState

private val demo = DadosLocaisFallback.obterCategoriaCompleta(DadosLocaisFallback.ID_NOTEBOOKS)!!.let { d ->
    AvaliacaoUiState(
        categorias = DadosLocaisFallback.categorias, categoriaSelecionada = d.categoria,
        criterios = d.criterios, produtos = d.produtos,
        valoresEditados = d.valores.associate { (it.produtoId to it.criterioId) to it.valor.toString().replace('.', ',') }
    )
}

@Preview(showBackground = true) @Composable private fun PvCategorias() = ComparaTheme { T02CategoriasScreen(demo, {}, {}) }
@Preview(showBackground = true) @Composable private fun PvProdutos() = ComparaTheme { T03ProdutosScreen(demo, {}, {}, {}) }
@Preview(showBackground = true) @Composable private fun PvValores() = ComparaTheme { T06AvaliacaoProdutosScreen(demo, {}, { _, _, _ -> }, {}, {}) }
