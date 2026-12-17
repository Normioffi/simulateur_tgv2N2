package fr.simulaniki.tgv2n2

sealed class Settings(
    val title: String,
    val description: String? = null,
) {
    data class Text(
        val key: String,
        val enabled: Boolean,
        val hint: String,
    ) : Settings(key)

    data class Switch(
        val key: String,
        val enabled: Boolean,
        val onChange: (Boolean) -> Unit,
    ) : Settings(key)

    data class Slider(
        val key: String,
        val value: Float,
        val min: Float,
        val max: Float,
        val onChange: (Float) -> Unit,
    ) : Settings(key)

    data class Selection(
        val key: String,
        val options: List<String>,
        val selected: String,
        val onChange: (String) -> Unit,
    ) : Settings(key)
}
