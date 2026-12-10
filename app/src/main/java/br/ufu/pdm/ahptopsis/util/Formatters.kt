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

    /** Característica ou nota sem casas desnecessárias: 15.035, 1,24, 14,5, 9. */
    fun number(value: Double): String {
        val format = NumberFormat.getNumberInstance(ptBR)
        format.minimumFractionDigits = 0
        format.maximumFractionDigits = 2
        return format.format(value)
    }

    /** Valor com a unidade do critério; preço vira moeda ("R$ 12.999,00"). */
    fun withUnit(value: Double, unit: String): String =
        if (unit == "R$") currency(value) else "${number(value)} $unit"

    /** Formata uma fração (0 a 1, como os pesos do AHP) como percentual, ex.: "42,3%". */
    fun percent(fraction: Double, decimals: Int = 1): String {
        val format = NumberFormat.getPercentInstance(ptBR)
        format.minimumFractionDigits = decimals
        format.maximumFractionDigits = decimals
        return format.format(fraction)
    }
}
