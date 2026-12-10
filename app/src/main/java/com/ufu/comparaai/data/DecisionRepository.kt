package com.ufu.comparaai.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.ufu.comparaai.model.Categoria
import com.ufu.comparaai.model.CategoriaCompleta
import com.ufu.comparaai.model.Criterio
import com.ufu.comparaai.model.Produto
import com.ufu.comparaai.model.TipoCriterio
import com.ufu.comparaai.model.ValorProduto
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class DecisionRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val COLECAO_CATEGORIAS = "categorias"
        private const val COLECAO_CRITERIOS = "criterios"
        private const val COLECAO_PRODUTOS = "produtos"
        private const val COLECAO_VALORES = "valores_produto"
        private const val TIMEOUT_FIRESTORE_MS = 5000L
    }

    // Cache em memória da última leitura (RNF21)
    private var cacheCategorias: List<Categoria>? = null
    private val cacheCategoriasCompletas = mutableMapOf<String, CategoriaCompleta>()

    var usandoFallbackLocal: Boolean = false
        private set

    /**
     * Carrega a lista de categorias do Firestore ordenadas por [Categoria.ordem].
     * Em caso de falha de rede ou coleção vazia, retorna fallback local em memória.
     */
    suspend fun carregarCategorias(): Result<List<Categoria>> {
        return try {
            val snapshot = withTimeout(TIMEOUT_FIRESTORE_MS) {
                firestore.collection(COLECAO_CATEGORIAS)
                    .get()
                    .await()
            }

            val lista = snapshot.documents
                .mapNotNull { mapearCategoria(it) }
                .sortedBy { it.ordem }

            if (lista.size >= 2) {
                cacheCategorias = lista
                usandoFallbackLocal = false
                Result.success(lista)
            } else {
                usarFallbackCategorias()
            }
        } catch (e: Exception) {
            usarFallbackCategorias()
        }
    }

    /**
     * Carrega uma categoria completa: categoria, 5 critérios ordenados, 4 produtos e 20 valores.
     * Em caso de falha de rede ou dados incompletos no Firestore, aciona o fallback local.
     */
    suspend fun carregarCategoriaCompleta(categoriaId: String): Result<CategoriaCompleta> {
        return try {
            withTimeout(TIMEOUT_FIRESTORE_MS) {
                val docCategoria = firestore.collection(COLECAO_CATEGORIAS)
                    .document(categoriaId)
                    .get()
                    .await()

                val categoria = mapearCategoria(docCategoria)
                    ?: return@withTimeout usarFallbackCategoriaCompleta(categoriaId)

                val snapCriterios = firestore.collection(COLECAO_CRITERIOS)
                    .whereEqualTo("categoriaId", categoriaId)
                    .get()
                    .await()

                val criterios = snapCriterios.documents
                    .mapNotNull { mapearCriterio(it) }
                    .sortedBy { it.ordem }

                val snapProdutos = firestore.collection(COLECAO_PRODUTOS)
                    .whereEqualTo("categoriaId", categoriaId)
                    .get()
                    .await()

                val produtos = snapProdutos.documents
                    .mapNotNull { mapearProduto(it) }
                    .sortedBy { it.id }

                if (criterios.size != 5 || produtos.size != 4) {
                    return@withTimeout usarFallbackCategoriaCompleta(categoriaId)
                }

                val produtosIds = produtos.map { it.id }
                val snapValores = firestore.collection(COLECAO_VALORES)
                    .whereIn("produtoId", produtosIds)
                    .get()
                    .await()

                val valores = snapValores.documents
                    .mapNotNull { mapearValorProduto(it) }

                val completa = CategoriaCompleta(
                    categoria = categoria,
                    criterios = criterios,
                    produtos = produtos,
                    valores = valores
                )

                if (ValidadorAvaliacao.validarCategoriaCompleta(completa)) {
                    cacheCategoriasCompletas[categoriaId] = completa
                    usandoFallbackLocal = false
                    Result.success(completa)
                } else {
                    usarFallbackCategoriaCompleta(categoriaId)
                }
            }
        } catch (e: Exception) {
            usarFallbackCategoriaCompleta(categoriaId)
        }
    }

    /**
     * Popula o Firestore automaticamente com as 2 categorias, 10 critérios, 8 produtos e 40 valores
     * caso a coleção "categorias" ainda esteja vazia. Útil para preparar a demonstração ao vivo.
     */
    suspend fun popularFirestoreSeVazio(): Result<Boolean> {
        return try {
            val existentes = withTimeout(TIMEOUT_FIRESTORE_MS) {
                firestore.collection(COLECAO_CATEGORIAS).limit(1).get().await()
            }
            if (!existentes.isEmpty) {
                return Result.success(false)
            }

            val batch = firestore.batch()

            for (cat in DadosLocaisFallback.categorias) {
                val ref = firestore.collection(COLECAO_CATEGORIAS).document(cat.id)
                batch.set(ref, cat)
            }

            for (crit in DadosLocaisFallback.criterios) {
                val ref = firestore.collection(COLECAO_CRITERIOS).document(crit.id)
                batch.set(ref, crit)
            }

            for (prod in DadosLocaisFallback.produtos) {
                val ref = firestore.collection(COLECAO_PRODUTOS).document(prod.id)
                batch.set(ref, prod)
            }

            for (valor in DadosLocaisFallback.valores) {
                val docId = "${valor.produtoId}_${valor.criterioId}"
                val ref = firestore.collection(COLECAO_VALORES).document(docId)
                batch.set(ref, valor)
            }

            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun usarFallbackCategorias(): Result<List<Categoria>> {
        usandoFallbackLocal = true
        val lista = cacheCategorias ?: DadosLocaisFallback.categorias
        return Result.success(lista)
    }

    private fun usarFallbackCategoriaCompleta(categoriaId: String): Result<CategoriaCompleta> {
        usandoFallbackLocal = true
        val dados = cacheCategoriasCompletas[categoriaId]
            ?: DadosLocaisFallback.obterCategoriaCompleta(categoriaId)

        return if (dados != null) {
            Result.success(dados)
        } else {
            Result.failure(IllegalArgumentException("Categoria não encontrada: $categoriaId"))
        }
    }

    private fun mapearCategoria(doc: DocumentSnapshot): Categoria? {
        if (!doc.exists()) return null
        return Categoria(
            id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
            nome = doc.getString("nome") ?: return null,
            descricao = doc.getString("descricao") ?: "",
            imagemUrl = doc.getString("imagemUrl") ?: "",
            ordem = (doc.getLong("ordem") ?: 0L).toInt()
        )
    }

    private fun mapearCriterio(doc: DocumentSnapshot): Criterio? {
        if (!doc.exists()) return null
        val tipoStr = doc.getString("tipo") ?: TipoCriterio.BENEFICIO.name
        val tipo = runCatching { TipoCriterio.valueOf(tipoStr.uppercase()) }
            .getOrDefault(TipoCriterio.BENEFICIO)

        return Criterio(
            id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
            categoriaId = doc.getString("categoriaId") ?: "",
            ordem = (doc.getLong("ordem") ?: 0L).toInt(),
            codigo = doc.getString("codigo") ?: "",
            nome = doc.getString("nome") ?: return null,
            descricao = doc.getString("descricao") ?: "",
            tipo = tipo,
            unidade = doc.getString("unidade") ?: "",
            minimo = doc.getDouble("minimo"),
            maximo = doc.getDouble("maximo")
        )
    }

    private fun mapearProduto(doc: DocumentSnapshot): Produto? {
        if (!doc.exists()) return null
        val rawMap = doc.get("caracteristicas") as? Map<*, *>
        val caracteristicas = rawMap
            ?.mapNotNull { (k, v) ->
                val chave = k?.toString()
                val valor = v?.toString()
                if (chave != null && valor != null) chave to valor else null
            }
            ?.toMap()
            ?: emptyMap()

        return Produto(
            id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
            categoriaId = doc.getString("categoriaId") ?: "",
            nome = doc.getString("nome") ?: return null,
            perfil = doc.getString("perfil") ?: "",
            modelo = doc.getString("modelo") ?: "",
            fabricante = doc.getString("fabricante") ?: "",
            fotoUrl = doc.getString("fotoUrl") ?: "",
            caracteristicas = caracteristicas
        )
    }

    private fun mapearValorProduto(doc: DocumentSnapshot): ValorProduto? {
        if (!doc.exists()) return null
        val valorNumerico = doc.getDouble("valor") ?: return null
        return ValorProduto(
            produtoId = doc.getString("produtoId") ?: return null,
            criterioId = doc.getString("criterioId") ?: return null,
            valor = valorNumerico,
            fonte = doc.getString("fonte") ?: "",
            dataColeta = doc.getString("dataColeta") ?: ""
        )
    }
}