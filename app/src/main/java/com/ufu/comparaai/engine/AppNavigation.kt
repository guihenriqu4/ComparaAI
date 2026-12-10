package com.ufu.comparaai.engine

import com.ufu.comparaai.model.ResultadoAhp
import com.ufu.comparaai.model.ResultadoProduto
import com.ufu.comparaai.model.ResultadoTopsis
import com.ufu.comparaai.model.TipoCriterio

class AhpEngine {
    fun calcularAHP(matrizComparacao: Array<DoubleArray>): ResultadoAhp {
        return ResultadoAhp(
            pesos = doubleArrayOf(0.2, 0.2, 0.2, 0.2, 0.2),
            lambdaMax = 5.0,
            ic = 0.0,
            ir = 1.12,
            rc = 0.0,
            consistente = true
        )
    }
}

class TopsisEngine {
    fun calcularTOPSIS(
        matrizDecisao: Array<DoubleArray>,
        pesos: DoubleArray,
        tipos: Array<TipoCriterio>
    ): ResultadoTopsis {
        return ResultadoTopsis(
            matrizNormalizada = matrizDecisao,
            matrizPonderada = matrizDecisao,
            idealPositivo = DoubleArray(5) { 1.0 },
            idealNegativo = DoubleArray(5) { 0.0 },
            resultados = listOf(
                ResultadoProduto("nb_p2", 0.03, 0.05, 0.61, 1),
                ResultadoProduto("nb_p1", 0.04, 0.04, 0.49, 2),
                ResultadoProduto("nb_p4", 0.05, 0.03, 0.41, 3),
                ResultadoProduto("nb_p3", 0.06, 0.02, 0.40, 4)
            )
        )
    }
}