package fr.simulaniki.tgv2n2

/**
 * Les codes de ***TVM*** pour choisir la *vitesse* et le *type* à afficher sur l'écran principal.
 */
enum class TVMCode(
    /**
     * Code à indiquer obligatoirement.
     */
    val code: String,
    val drawable: Int,
    val color: Int,
    val centaine: String,
    val dizaine: String,
    val unite: String,
) {
    // Codes de sécurité
    Unarmed("unarmed", red_cube, black, "", "", ""),
    // Codes de plafond

    P320("p4", green_cube, white, "3", "2", "0"),
    P300("p3", green_cube, white, "3", "0", "0"),
    P270("p270", green_cube, white, "2", "7", "0"),
    P230("p1", green_cube, white, "2", "3", "0"),
    P220("p220", green_cube, white, "2", "2", "0"),
    P200("p200", green_cube, white, "2", "0", "0"),
    P160("p5", green_cube, white, "1", "6", "0"),

    // Codes d'annonce

    A300("a300", white_los, black, "3", "0", "0"),
    A270("a10", white_los, black, "2", "7", "0"),
    A230("a7", white_los, black, "2", "3", "0"),
    A220("a10", white_los, black, "2", "2", "0"),
    A200("a9", white_los, black, "2", "0", "0"),
    A170("a7", white_los, black, "1", "7", "0"),
    A160("a4", white_los, black, "1", "6", "0"),
    A130("a130", white_los, black, "1", "3", "0"),
    A100("a100", white_los, black, "1", "0", "0"),
    A080("a80", white_los, black, "0", "8", "0"),
    A060("a60", white_los, black, "0", "6", "0"),

    // Codes d'exécution
    E270("e11", black_cube, white, "2", "7", "0"),
    E230("e9", black_cube, white, "2", "3", "0"),
    E220("e8", black_cube, white, "2", "2", "0"),
    E200("e10", black_cube, white, "2", "0", "0"),
    E170("e7", black_cube, white, "1", "7", "0"),
    E160("e6", black_cube, white, "1", "6", "0"),
    E130("e5", black_cube, white, "1", "3", "0"),
    E080("e4", black_cube, white, "0", "8", "0"),
    E060("e3", black_cube, white, "0", "6", "0"),

    // Code d'arrêt

    Rouge("rouge", red_los, black, "0", "0", "0"),
    ;

    companion object {
        fun fromCode(code: String): TVMCode? = entries.firstOrNull { it.code == code }
    }
}
