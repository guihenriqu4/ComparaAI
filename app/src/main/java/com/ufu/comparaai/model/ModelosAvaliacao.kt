package com.ufu.comparaai.model

enum class LadoPreferido {
    A,
    IGUAL,
    B
}

data class ComparacaoPareada(
    val criterioAId: String,
    val criterioBId: String,
    val intensidade: Int = 1,
    val preferido: LadoPreferido = LadoPreferido.IGUAL
)

data class ResultadoAhp(
    val pesos: DoubleArray,
    val lambdaMax: Double,
    val ic: Double,
    val ir: Double,
    val rc: Double,
    val consistente: Boolean
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ResultadoAhp) return false
        return pesos.contentEquals(other.pesos) &&
                lambdaMax == other.lambdaMax &&
                ic == other.ic &&
                ir == other.ir &&
                rc == other.rc &&
                consistente == other.consistente
    }

    override fun hashCode(): Int {
        var result = pesos.contentHashCode()
        result = 31 * result + lambdaMax.hashCode()
        result = 31 * result + ic.hashCode()
        result = 31 * result + ir.hashCode()
        result = 31 * result + rc.hashCode()
        result = 31 * result + consistente.hashCode()
        return result
    }
}

data class ResultadoProduto(
    val produtoId: String,
    val dMais: Double,
    val dMenos: Double,
    val cc: Double,
    val posicao: Int
)

data class ResultadoTopsis(
    val matrizNormalizada: Array<DoubleArray>,
    val matrizPonderada: Array<DoubleArray>,
    val idealPositivo: DoubleArray,
    val idealNegativo: DoubleArray,
    val resultados: List<ResultadoProduto>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ResultadoTopsis) return false
        return matrizNormalizada.contentDeepEquals(other.matrizNormalizada) &&
                matrizPonderada.contentDeepEquals(other.matrizPonderada) &&
                idealPositivo.contentEquals(other.idealPositivo) &&
                idealNegativo.contentEquals(other.idealNegativo) &&
                resultados == other.resultados
    }

    override fun hashCode(): Int {
        var result = matrizNormalizada.contentDeepHashCode()
        result = 31 * result + matrizPonderada.contentDeepHashCode()
        result = 31 * result + idealPositivo.contentHashCode()
        result = 31 * result + idealNegativo.contentHashCode()
        result = 31 * result + resultados.hashCode()
        return result
    }
}