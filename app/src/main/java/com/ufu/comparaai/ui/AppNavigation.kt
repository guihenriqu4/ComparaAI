package com.ufu.comparaai.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ufu.comparaai.ui.screens.*

@Composable
fun AppNavigation(viewModel: DecisionViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val voltar = { navController.popBackStack(); Unit }

    ComparaTheme {
        NavHost(navController = navController, startDestination = "T01") {
            composable("T01") {
                T01SplashScreen(onTimeout = {
                    navController.navigate("T02") { popUpTo("T01") { inclusive = true } }
                })
            }
            composable("T02") {
                T02CategoriasScreen(
                    uiState = uiState,
                    onCategoria = { id -> viewModel.selecionarCategoria(id) { navController.navigate("T03") } },
                    onTentarNovamente = { viewModel.carregarCategorias() }
                )
            }
            composable("T03") {
                T03ProdutosScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onDetalhes = { id -> navController.navigate("T04/$id") },
                    onIniciar = { navController.navigate("T05") }
                )
            }
            composable("T04/{produtoId}") { entry ->
                T04DetalhesProdutoScreen(
                    uiState = uiState,
                    produtoId = entry.arguments?.getString("produtoId"),
                    onVoltar = voltar
                )
            }
            composable("T05") {
                T05ComparacaoAhpScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onAtualizar = { i, lado, intensidade -> viewModel.atualizarComparacaoAhp(i, lado, intensidade) },
                    onExemplo = { viewModel.aplicarExemploConsistenteAhp() },
                    onAvancar = { navController.navigate("T06") }
                )
            }
            composable("T06") {
                T06AvaliacaoProdutosScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onValor = { p, c, texto -> viewModel.atualizarValorProduto(p, c, texto) },
                    onExemplo = { viewModel.restaurarValoresValidos() },
                    onAvancar = { navController.navigate("T07") }
                )
            }
            composable("T07") {
                T07ResumoScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onProcessar = { viewModel.processarTopsis { navController.navigate("T08") } }
                )
            }
            composable("T08") {
                T08RankingScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onDetalhesProduto = { id -> navController.navigate("T04/$id") },
                    onDetalhamento = { navController.navigate("T09") },
                    onNovaAvaliacao = {
                        viewModel.iniciarNovaAvaliacao()
                        navController.navigate("T02") { popUpTo("T02") { inclusive = true } }
                    }
                )
            }
            composable("T09") {
                T09DetalhamentoScreen(uiState = uiState, onVoltar = voltar)
            }
        }
    }
}