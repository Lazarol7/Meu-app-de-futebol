package com.example.data

data class TacticalSlot(
    val slotIndex: Int,
    val defaultNumber: Int,
    val shortCode: String,
    val fullPosition: String,
    val xFraction: Float, // 0f (left) .. 1f (right)
    val yFraction: Float  // 0f (top/attack) .. 1f (bottom/goalkeeper)
)

data class FormationSpec(
    val name: String,
    val shortCode: String,
    val slots: List<TacticalSlot>
)

object TacticsConfig {
    val formations: List<FormationSpec> = listOf(
        FormationSpec(
            name = "4-3-3 Ofensivo Clássico",
            shortCode = "4-3-3",
            slots = listOf(
                TacticalSlot(0, 1, "GR", "Guarda-Redes (GR)", 0.50f, 0.89f),
                TacticalSlot(1, 2, "LD", "Lateral Direito (LD)", 0.84f, 0.70f),
                TacticalSlot(2, 3, "DCD", "Defesa Central Direito (DCD)", 0.62f, 0.73f),
                TacticalSlot(3, 4, "DCE", "Defesa Central Esquerdo (DCE)", 0.38f, 0.73f),
                TacticalSlot(4, 6, "LE", "Lateral Esquerdo (LE)", 0.16f, 0.70f),
                TacticalSlot(5, 5, "VOL", "Médio Defensivo / Trinco (VOL)", 0.50f, 0.54f),
                TacticalSlot(6, 8, "MCD", "Médio Centro Direito (MCD)", 0.71f, 0.44f),
                TacticalSlot(7, 7, "MCE", "Médio Centro Esquerdo (MCE)", 0.29f, 0.44f),
                TacticalSlot(8, 11, "ED", "Ponta / Extremo Direito (ED)", 0.81f, 0.21f),
                TacticalSlot(9, 9, "PL", "Ponta de Lança / Avançado (PL)", 0.50f, 0.14f),
                TacticalSlot(10, 10, "EE", "Ponta / Extremo Esquerdo (EE)", 0.19f, 0.21f)
            )
        ),
        FormationSpec(
            name = "4-4-2 Losango",
            shortCode = "4-4-2",
            slots = listOf(
                TacticalSlot(0, 1, "GR", "Guarda-Redes (GR)", 0.50f, 0.89f),
                TacticalSlot(1, 2, "LD", "Lateral Direito (LD)", 0.84f, 0.71f),
                TacticalSlot(2, 3, "DCD", "Defesa Central Direito (DCD)", 0.62f, 0.73f),
                TacticalSlot(3, 4, "DCE", "Defesa Central Esquerdo (DCE)", 0.38f, 0.73f),
                TacticalSlot(4, 6, "LE", "Lateral Esquerdo (LE)", 0.16f, 0.71f),
                TacticalSlot(5, 5, "VOL", "Médio Defensivo (VOL)", 0.50f, 0.56f),
                TacticalSlot(6, 8, "MD", "Médio Direito (MD)", 0.76f, 0.44f),
                TacticalSlot(7, 7, "ME", "Médio Esquerdo (ME)", 0.24f, 0.44f),
                TacticalSlot(8, 10, "MO", "Médio Ofensivo / 10 (MO)", 0.50f, 0.32f),
                TacticalSlot(9, 9, "AVD", "Segundo Avançado (AVD)", 0.65f, 0.16f),
                TacticalSlot(10, 11, "AVE", "Ponta de Lança (AVE)", 0.35f, 0.16f)
            )
        ),
        FormationSpec(
            name = "4-2-3-1 Moderno",
            shortCode = "4-2-3-1",
            slots = listOf(
                TacticalSlot(0, 1, "GR", "Guarda-Redes (GR)", 0.50f, 0.89f),
                TacticalSlot(1, 2, "LD", "Lateral Direito (LD)", 0.84f, 0.72f),
                TacticalSlot(2, 3, "DCD", "Defesa Central Direito (DCD)", 0.62f, 0.74f),
                TacticalSlot(3, 4, "DCE", "Defesa Central Esquerdo (DCE)", 0.38f, 0.74f),
                TacticalSlot(4, 6, "LE", "Lateral Esquerdo (LE)", 0.16f, 0.72f),
                TacticalSlot(5, 5, "VOLD", "Primeiro Volante (VOLD)", 0.64f, 0.55f),
                TacticalSlot(6, 8, "VOLE", "Segundo Volante (VOLE)", 0.36f, 0.55f),
                TacticalSlot(7, 7, "ED", "Extremo Direito (ED)", 0.80f, 0.35f),
                TacticalSlot(8, 10, "MO", "Médio Ofensivo (MO)", 0.50f, 0.34f),
                TacticalSlot(9, 11, "EE", "Ponta / Extremo Esquerdo (EE)", 0.20f, 0.35f),
                TacticalSlot(10, 9, "PL", "Ponta de Lança (PL)", 0.50f, 0.15f)
            )
        ),
        FormationSpec(
            name = "3-5-2 Equilibrado",
            shortCode = "3-5-2",
            slots = listOf(
                TacticalSlot(0, 1, "GR", "Guarda-Redes (GR)", 0.50f, 0.89f),
                TacticalSlot(1, 2, "DCD", "Defesa Central Direito (DCD)", 0.75f, 0.73f),
                TacticalSlot(2, 3, "LIB", "Líbero / Central (LIB)", 0.50f, 0.75f),
                TacticalSlot(3, 4, "DCE", "Defesa Central Esquerdo (DCE)", 0.25f, 0.73f),
                TacticalSlot(4, 7, "ALD", "Ala Direito (ALD)", 0.86f, 0.48f),
                TacticalSlot(5, 5, "VOL", "Médio Defensivo (VOL)", 0.50f, 0.54f),
                TacticalSlot(6, 8, "MC", "Médio Centro (MC)", 0.67f, 0.42f),
                TacticalSlot(7, 10, "MO", "Médio Ofensivo (MO)", 0.33f, 0.42f),
                TacticalSlot(8, 6, "ALE", "Ala Esquerdo (ALE)", 0.14f, 0.48f),
                TacticalSlot(9, 9, "AVD", "Avançado Direito (AVD)", 0.65f, 0.17f),
                TacticalSlot(10, 11, "AVE", "Avançado Esquerdo (AVE)", 0.35f, 0.17f)
            )
        )
    )

    fun byName(name: String): FormationSpec =
        formations.firstOrNull { it.name.equals(name, ignoreCase = true) || it.shortCode.equals(name, ignoreCase = true) }
            ?: formations.first()

    fun initialsFor(name: String, shirtNumber: Int): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "#$shirtNumber"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
        }
    }
}
