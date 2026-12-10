package br.ufu.pdm.ahptopsis.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Funções de formatação numérica em português (RNF10, RNF12): vírgula decimal, moeda em R$
 * e número fixo de casas decimais para não exibir excesso de dígitos.
 */
object Formatters {

    private val ptBR = Locale("pt", "BR")

    fun currency(value: Double): String =
        NumberFormat.getCurrencyInstance(ptBR).format(value)

    fun decimal(value: Double, decimals: Int = 2): String {
        val format = NumberFormat.getNumberInstance(ptBR)
        format.minimumFractionDigits = decimals
        format.maximumFractionDigits = decimals
        return format.format(value)
    }

    /** Formata uma fração (0 a 1, como os pesos do AHP) como percentual, ex.: "42,3%". */
    fun percent(fraction: Double, decimals: Int = 1): String {
        val format = NumberFormat.getPercentInstance(ptBR)
        format.minimumFractionDigits = decimals
        format.maximumFractionDigits = decimals
        return format.format(fraction)
    }
}
