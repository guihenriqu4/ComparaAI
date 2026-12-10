package com.ufu.comparaai.data

import com.ufu.comparaai.model.Categoria
import com.ufu.comparaai.model.CategoriaCompleta
import com.ufu.comparaai.model.Criterio
import com.ufu.comparaai.model.Produto
import com.ufu.comparaai.model.TipoCriterio
import com.ufu.comparaai.model.ValorProduto

object DadosLocaisFallback {

    const val ID_NOTEBOOKS = "notebooks_corporativos"
    const val ID_SMARTPHONES = "smartphones_premium"

    val categorias: List<Categoria> = listOf(
        Categoria(
            id = ID_NOTEBOOKS,
            nome = "Notebooks Corporativos",
            descricao = "Ultrabooks e estações de trabalho voltados à produtividade empresarial, mobilidade e autonomia.",
            imagemUrl = "",
            ordem = 1
        ),
        Categoria(
            id = ID_SMARTPHONES,
            nome = "Smartphones Premium",
            descricao = "Aparelhos topo de linha avaliados em desempenho bruto, câmeras, bateria, armazenamento e preço.",
            imagemUrl = "",
            ordem = 2
        )
    )

    val criterios: List<Criterio> = listOf(
        // Critérios - Notebooks Corporativos (Tabela 3 do Relatório)
        Criterio(
            id = "nb_c1",
            categoriaId = ID_NOTEBOOKS,
            ordem = 1,
            codigo = "C1",
            nome = "Desempenho (CPU/RAM)",
            descricao = "Pontuação multicore de referência (PassMark/Cinebench) combinada à memória.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "pontos",
            minimo = 4000.0,
            maximo = 25000.0
        ),
        Criterio(
            id = "nb_c2",
            categoriaId = ID_NOTEBOOKS,
            ordem = 2,
            codigo = "C2",
            nome = "Preço de aquisição",
            descricao = "Valor médio de mercado à vista no varejo corporativo brasileiro.",
            tipo = TipoCriterio.CUSTO,
            unidade = "R$",
            minimo = 3000.0,
            maximo = 20000.0
        ),
        Criterio(
            id = "nb_c3",
            categoriaId = ID_NOTEBOOKS,
            ordem = 3,
            codigo = "C3",
            nome = "Autonomia de bateria",
            descricao = "Duração estimada em uso contínuo de escritório e navegação Wi-Fi.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "horas",
            minimo = 4.0,
            maximo = 20.0
        ),
        Criterio(
            id = "nb_c4",
            categoriaId = ID_NOTEBOOKS,
            ordem = 4,
            codigo = "C4",
            nome = "Peso/portabilidade",
            descricao = "Peso total do equipamento sem carregador.",
            tipo = TipoCriterio.CUSTO,
            unidade = "kg",
            minimo = 0.8,
            maximo = 3.0
        ),
        Criterio(
            id = "nb_c5",
            categoriaId = ID_NOTEBOOKS,
            ordem = 5,
            codigo = "C5",
            nome = "Qualidade de construção",
            descricao = "Avaliação técnica de chassi, dobradiças, teclado e certificação militar.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "nota 1-10",
            minimo = 1.0,
            maximo = 10.0
        ),

        // Critérios - Smartphones Premium (Tabela 4 do Relatório)
        Criterio(
            id = "sp_c1",
            categoriaId = ID_SMARTPHONES,
            ordem = 1,
            codigo = "C1",
            nome = "Desempenho (Geekbench)",
            descricao = "Pontuação Multi-Core no benchmark Geekbench 6.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "pontos",
            minimo = 3000.0,
            maximo = 12000.0
        ),
        Criterio(
            id = "sp_c2",
            categoriaId = ID_SMARTPHONES,
            ordem = 2,
            codigo = "C2",
            nome = "Preço de venda",
            descricao = "Preço médio de varejo no Brasil para a versão de entrada da linha.",
            tipo = TipoCriterio.CUSTO,
            unidade = "R$",
            minimo = 2500.0,
            maximo = 15000.0
        ),
        Criterio(
            id = "sp_c3",
            categoriaId = ID_SMARTPHONES,
            ordem = 3,
            codigo = "C3",
            nome = "Qualidade de câmeras",
            descricao = "Nota consolidada de fotografia e vídeo em diferentes condições de luz.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "nota 1-10",
            minimo = 1.0,
            maximo = 10.0
        ),
        Criterio(
            id = "sp_c4",
            categoriaId = ID_SMARTPHONES,
            ordem = 4,
            codigo = "C4",
            nome = "Autonomia de bateria (capacidade)",
            descricao = "Capacidade nominal da bateria em miliampere-hora.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "mAh",
            minimo = 3000.0,
            maximo = 7000.0
        ),
        Criterio(
            id = "sp_c5",
            categoriaId = ID_SMARTPHONES,
            ordem = 5,
            codigo = "C5",
            nome = "Armazenamento interno",
            descricao = "Capacidade de armazenamento interno em gigabytes.",
            tipo = TipoCriterio.BENEFICIO,
            unidade = "GB",
            minimo = 128.0,
            maximo = 1024.0
        )
    )

    val produtos: List<Produto> = listOf(
        // 4 Notebooks Corporativos
        Produto(
            id = "nb_p1",
            categoriaId = ID_NOTEBOOKS,
            nome = "Dell Latitude 5450",
            perfil = "Equilíbrio Corporativo",
            modelo = "Latitude 5450",
            fabricante = "Dell",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Intel Core Ultra 5 125U",
                "RAM" to "16 GB DDR5",
                "Armazenamento" to "SSD NVMe 512 GB",
                "Tela" to "14\" Full HD IPS Antirreflexo",
                "Bateria" to "54 Wh · até 10,5 horas",
                "Peso" to "1,40 kg"
            )
        ),
        Produto(
            id = "nb_p2",
            categoriaId = ID_NOTEBOOKS,
            nome = "Lenovo ThinkPad T14 Gen 5",
            perfil = "Robustez e Teclado",
            modelo = "ThinkPad T14 Gen 5",
            fabricante = "Lenovo",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Intel Core Ultra 7 155U",
                "RAM" to "16 GB DDR5",
                "Armazenamento" to "SSD NVMe 512 GB",
                "Tela" to "14\" WUXGA IPS 400 nits",
                "Bateria" to "52,5 Wh · até 11,5 horas",
                "Peso" to "1,38 kg"
            )
        ),
        Produto(
            id = "nb_p3",
            categoriaId = ID_NOTEBOOKS,
            nome = "HP EliteBook 840 G11",
            perfil = "Executivo Premium",
            modelo = "EliteBook 840 G11",
            fabricante = "HP",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Intel Core Ultra 7 155H",
                "RAM" to "32 GB DDR5",
                "Armazenamento" to "SSD NVMe 1 TB",
                "Tela" to "14\" WUXGA IPS",
                "Bateria" to "56 Wh · até 12,0 horas",
                "Peso" to "1,41 kg"
            )
        ),
        Produto(
            id = "nb_p4",
            categoriaId = ID_NOTEBOOKS,
            nome = "ASUS ExpertBook B5",
            perfil = "Ultraleve e Custo-Benefício",
            modelo = "ExpertBook B5 (B5404)",
            fabricante = "ASUS",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Intel Core Ultra 5 125H",
                "RAM" to "16 GB DDR5",
                "Armazenamento" to "SSD NVMe 512 GB",
                "Tela" to "14\" WUXGA Antirreflexo",
                "Bateria" to "63 Wh · até 11,0 horas",
                "Peso" to "1,29 kg"
            )
        ),

        // 4 Smartphones Premium
        Produto(
            id = "sp_p1",
            categoriaId = ID_SMARTPHONES,
            nome = "Samsung Galaxy S24 Ultra",
            perfil = "Produtividade e S Pen",
            modelo = "SM-S928B",
            fabricante = "Samsung",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Snapdragon 8 Gen 3 for Galaxy",
                "RAM" to "12 GB LPDDR5X",
                "Armazenamento" to "256 GB UFS 4.0",
                "Tela" to "6,8\" Dynamic AMOLED 2X 120 Hz",
                "Câmera Principal" to "200 MP OIS + Teleobjetiva 5x",
                "Bateria" to "5.000 mAh"
            )
        ),
        Produto(
            id = "sp_p2",
            categoriaId = ID_SMARTPHONES,
            nome = "Apple iPhone 15 Pro Max",
            perfil = "Ecossistema e Vídeo ProRes",
            modelo = "A3106",
            fabricante = "Apple",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Apple A17 Pro (3 nm)",
                "RAM" to "8 GB",
                "Armazenamento" to "256 GB NVMe",
                "Tela" to "6,7\" Super Retina XDR ProMotion",
                "Câmera Principal" to "48 MP + Periscópio 5x",
                "Bateria" to "4.441 mAh"
            )
        ),
        Produto(
            id = "sp_p3",
            categoriaId = ID_SMARTPHONES,
            nome = "Google Pixel 9 Pro",
            perfil = "Fotografia Computacional e IA",
            modelo = "GEC77",
            fabricante = "Google",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Google Tensor G4",
                "RAM" to "16 GB LPDDR5X",
                "Armazenamento" to "256 GB",
                "Tela" to "6,3\" Super Actua LTPO OLED",
                "Câmera Principal" to "50 MP Octa PD + Telefoto 48 MP",
                "Bateria" to "4.700 mAh"
            )
        ),
        Produto(
            id = "sp_p4",
            categoriaId = ID_SMARTPHONES,
            nome = "Xiaomi 14 Ultra",
            perfil = "Óptica Leica e Hardware Bruto",
            modelo = "24030PN60G",
            fabricante = "Xiaomi",
            fotoUrl = "",
            caracteristicas = mapOf(
                "Processador" to "Snapdragon 8 Gen 3",
                "RAM" to "16 GB LPDDR5X",
                "Armazenamento" to "512 GB UFS 4.0",
                "Tela" to "6,73\" LTPO AMOLED WQHD+ 120 Hz",
                "Câmera Principal" to "Quádrupla Leica 50 MP (1 polegada)",
                "Bateria" to "5.000 mAh"
            )
        )
    )

    val valores: List<ValorProduto> = listOf(
        // Valores - Notebooks Corporativos (4 produtos x 5 critérios = 20 valores)
        // Dell Latitude 5450 (nb_p1)
        ValorProduto("nb_p1", "nb_c1", 11450.0, "Notebookcheck / PassMark", "2026-12-05"),
        ValorProduto("nb_p1", "nb_c2", 6490.0, "Loja Oficial Dell Brasil", "2026-12-05"),
        ValorProduto("nb_p1", "nb_c3", 10.5, "Notebookcheck Wi-Fi Test", "2026-12-05"),
        ValorProduto("nb_p1", "nb_c4", 1.40, "Especificação Oficial Dell", "2026-12-05"),
        ValorProduto("nb_p1", "nb_c5", 8.2, "Análise Técnica Notebookcheck", "2026-12-05"),

        // Lenovo ThinkPad T14 Gen 5 (nb_p2)
        ValorProduto("nb_p2", "nb_c1", 12800.0, "Notebookcheck / PassMark", "2026-12-05"),
        ValorProduto("nb_p2", "nb_c2", 7299.0, "Loja Oficial Lenovo Brasil", "2026-12-05"),
        ValorProduto("nb_p2", "nb_c3", 11.5, "Notebookcheck Wi-Fi Test", "2026-12-05"),
        ValorProduto("nb_p2", "nb_c4", 1.38, "Especificação Oficial Lenovo", "2026-12-05"),
        ValorProduto("nb_p2", "nb_c5", 9.2, "Análise Técnica Notebookcheck", "2026-12-05"),

        // HP EliteBook 840 G11 (nb_p3)
        ValorProduto("nb_p3", "nb_c1", 14900.0, "Notebookcheck / PassMark", "2026-12-05"),
        ValorProduto("nb_p3", "nb_c2", 8390.0, "HP Store Brasil", "2026-12-05"),
        ValorProduto("nb_p3", "nb_c3", 12.0, "Notebookcheck Wi-Fi Test", "2026-12-05"),
        ValorProduto("nb_p3", "nb_c4", 1.41, "Especificação Oficial HP", "2026-12-05"),
        ValorProduto("nb_p3", "nb_c5", 9.0, "Análise Técnica Notebookcheck", "2026-12-05"),

        // ASUS ExpertBook B5 (nb_p4)
        ValorProduto("nb_p4", "nb_c1", 13200.0, "Notebookcheck / PassMark", "2026-12-05"),
        ValorProduto("nb_p4", "nb_c2", 5890.0, "Loja Oficial ASUS Brasil", "2026-12-05"),
        ValorProduto("nb_p4", "nb_c3", 11.0, "Notebookcheck Wi-Fi Test", "2026-12-05"),
        ValorProduto("nb_p4", "nb_c4", 1.29, "Especificação Oficial ASUS", "2026-12-05"),
        ValorProduto("nb_p4", "nb_c5", 8.0, "Análise Técnica Notebookcheck", "2026-12-05"),

        // Valores - Smartphones Premium (4 produtos x 5 critérios = 20 valores)
        // Samsung Galaxy S24 Ultra (sp_p1)
        ValorProduto("sp_p1", "sp_c1", 6740.0, "Geekbench 6 / GSMArena", "2026-12-05"),
        ValorProduto("sp_p1", "sp_c2", 6499.0, "Varejo Nacional (Zoom/Buscapé)", "2026-12-05"),
        ValorProduto("sp_p1", "sp_c3", 9.1, "DXOMARK / GSMArena Review", "2026-12-05"),
        ValorProduto("sp_p1", "sp_c4", 5000.0, "Ficha Técnica Samsung", "2026-12-05"),
        ValorProduto("sp_p1", "sp_c5", 256.0, "Ficha Técnica Samsung", "2026-12-05"),

        // Apple iPhone 15 Pro Max (sp_p2)
        ValorProduto("sp_p2", "sp_c1", 7180.0, "Geekbench 6 / GSMArena", "2026-12-05"),
        ValorProduto("sp_p2", "sp_c2", 7799.0, "Varejo Nacional (Zoom/Buscapé)", "2026-12-05"),
        ValorProduto("sp_p2", "sp_c3", 9.3, "DXOMARK / GSMArena Review", "2026-12-05"),
        ValorProduto("sp_p2", "sp_c4", 4441.0, "GSMArena / Especificação Técnica", "2026-12-05"),
        ValorProduto("sp_p2", "sp_c5", 256.0, "Ficha Técnica Apple", "2026-12-05"),

        // Google Pixel 9 Pro (sp_p3)
        ValorProduto("sp_p3", "sp_c1", 4750.0, "Geekbench 6 / GSMArena", "2026-12-05"),
        ValorProduto("sp_p3", "sp_c2", 6890.0, "Importadores / Marketplace Brasil", "2026-12-05"),
        ValorProduto("sp_p3", "sp_c3", 9.4, "DXOMARK / GSMArena Review", "2026-12-05"),
        ValorProduto("sp_p3", "sp_c4", 4700.0, "Ficha Técnica Google Store", "2026-12-05"),
        ValorProduto("sp_p3", "sp_c5", 256.0, "Ficha Técnica Google Store", "2026-12-05"),

        // Xiaomi 14 Ultra (sp_p4)
        ValorProduto("sp_p4", "sp_c1", 6690.0, "Geekbench 6 / GSMArena", "2026-12-05"),
        ValorProduto("sp_p4", "sp_c2", 7190.0, "Varejo Nacional / Marketplace", "2026-12-05"),
        ValorProduto("sp_p4", "sp_c3", 9.2, "DXOMARK / GSMArena Review", "2026-12-05"),
        ValorProduto("sp_p4", "sp_c4", 5000.0, "Ficha Técnica Xiaomi Global", "2026-12-05"),
        ValorProduto("sp_p4", "sp_c5", 512.0, "Ficha Técnica Xiaomi Global", "2026-12-05")
    )

    fun obterCategoriaCompleta(categoriaId: String): CategoriaCompleta? {
        val categoria = categorias.find { it.id == categoriaId } ?: return null
        val criteriosCategoria = criterios
            .filter { it.categoriaId == categoriaId }
            .sortedBy { it.ordem }
        val produtosCategoria = produtos
            .filter { it.categoriaId == categoriaId }
        val produtosIds = produtosCategoria.map { it.id }.toSet()
        val valoresCategoria = valores
            .filter { it.produtoId in produtosIds }

        return CategoriaCompleta(
            categoria = categoria,
            criterios = criteriosCategoria,
            produtos = produtosCategoria,
            valores = valoresCategoria
        )
    }
}