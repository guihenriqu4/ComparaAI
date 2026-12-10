package com.ufu.comparaai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(viewModel: DecisionViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = "T01") {
        composable("T01") {
            LaunchedEffect(Unit) {
                delay(1200)
                navController.navigate("T02") { popUpTo("T01") { inclusive = true } }
            }
            TelaPlaceholder("T01 - Splash Compara.ai")
        }
        composable("T02") {
            TelaPlaceholder("T02 - Categorias (${uiState.categorias.size} carregadas)") {
                uiState.categorias.forEach { cat ->
                    Button(onClick = {
                        viewModel.selecionarCategoria(cat.id) { navController.navigate("T03") }
                    }) { Text(cat.nome) }
                }
            }
        }
        composable("T03") {
            TelaPlaceholder("T03 - Produtos (${uiState.produtos.size})") {
                uiState.produtos.forEach { prod ->
                    OutlinedButton(onClick = { navController.navigate("T04/${prod.id}") }) {
                        Text("Detalhes: ${prod.nome}")
                    }
                }
                Button(onClick = { navController.navigate("T05") }) { Text("Iniciar avaliação") }
            }
        }
        composable("T04/{produtoId}") { entry ->
            val prodId = entry.arguments?.getString("produtoId")
            val prod = uiState.produtos.find { it.id == prodId }
            TelaPlaceholder("T04 - ${prod?.nome ?: "Produto"}") {
                Button(onClick = { navController.popBackStack() }) { Text("Voltar") }
            }
        }
        composable("T05") {
            TelaPlaceholder("T05 - Comparação AHP (RC = ${uiState.resultadoAhp?.rc})") {
                Button(onClick = { viewModel.aplicarExemploConsistenteAhp() }) { Text("Exemplo Consistente") }
                Button(
                    enabled = uiState.resultadoAhp?.consistente == true,
                    onClick = { navController.navigate("T06") }
                ) { Text("Avançar") }
            }
        }
        composable("T06") {
            TelaPlaceholder("T06 - Avaliação dos 20 Valores") {
                Button(onClick = { viewModel.restaurarValoresValidos() }) { Text("Preencher Exemplo Válido") }
                Button(onClick = { navController.navigate("T07") }) { Text("Resumo") }
            }
        }
        composable("T07") {
            TelaPlaceholder("T07 - Resumo e Confirmação") {
                OutlinedButton(onClick = { navController.popBackStack() }) { Text("Voltar e revisar") }
                Button(onClick = {
                    viewModel.processarTopsis { navController.navigate("T08") }
                }) { Text("Processar TOPSIS") }
            }
        }
        composable("T08") {
            TelaPlaceholder("T08 - Ranking TOPSIS") {
                Button(onClick = { navController.navigate("T09") }) { Text("Detalhamento") }
                OutlinedButton(onClick = {
                    viewModel.iniciarNovaAvaliacao()
                    navController.navigate("T02") { popUpTo("T02") { inclusive = true } }
                }) { Text("Nova avaliação") }
            }
        }
        composable("T09") {
            TelaPlaceholder("T09 - Detalhamento") {
                Button(onClick = { navController.popBackStack() }) { Text("Voltar ao ranking") }
            }
        }
    }
}

@Composable
private fun TelaPlaceholder(titulo: String, botoes: @Composable ColumnScope.() -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        botoes()
    }
}