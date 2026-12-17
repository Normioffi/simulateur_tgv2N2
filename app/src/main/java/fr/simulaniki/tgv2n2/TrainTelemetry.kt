package fr.simulaniki.tgv2n2

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Root(
    val version: String,
    val locomotive: String,
    val telemetry: Telemetry,
)

@Serializable
data class Telemetry(
    val speed: Speed,
    val tvm: Tvm,
    val kvb: Kvb,
    val etcs: Etcs,
    val traction: Traction,
    val brakes: Brakes,
    val doors: Doors,
    val pantograph: Pantograph,
    val lights: Lights,
    val sounds: Sounds2,
    val systems: Systems,
    val indicators: Indicators,
    val dmi: Dmi,
    val siac: Siac,
)

@Serializable
data class Speed(
    val kmh: Float = 0f,
    val aigIv: Float = 0f,
    val ivC: Float = 0f,
    val ivD: Float = 0f,
    val ivU: Float = 0f,
)

@Serializable
data class Tvm(
    val enabled: Int = 0,
    val code: Int = 0,
    val armementV1: Float = 0f,
    val armementV2: Float = 0f,
    val desarmement: Float = 0f,
    val plafond: Int = 0,
    val annonce: Int = 0,
    val execution: Int = 0,
    val urgence: Int = 0,
    val alerte: Int = 0,
    val beep: Int = 0,
)

@Serializable
data class Kvb(
    val voyantFu: Float = 0f,
    val voyantSv: Float = 0f,
    val voyantPs: Float = 0f,
    val voyantPe: Float = 0f,
    val afficheurFu: Float = 0f,
    val boutonManoeuvre: Float = 0f,
    val boutonManoeuvreAllume: Float = 0f,
    val boutonValidationAllume: Float = 0f,
    val boutonFranchissementAllume: Float = 0f,
    val boutonTestAllume: Float = 0f,
    val boutonFC: Float = 0f,
    val isolement: Float = 0f,
    val interrupteurIsolement: Float = 0f,
    val visualisateur: Float = 0f,
    val pa400Uc512: Float = 0f,
    val kvb888: Float = 0f,
    val mvp: Float = 0f,
    val mvpL: Float = 0f,
    val test: Float = 0f,
    val annulationSf: Float = 0f,
)

@Serializable
data class Etcs(
    val niveau: Float = 0f,
    val reset: Float = 0f,
    val maxSpeed: Float = 0f,
    val needles: Float = 0f,
    val target: Target,
    val traveledDistance: Float = 0f,
    val distanceParcourue: Float = 0f,
    val cursor: Cursor,
    val nextSpeedLimit: Float = 0f,
    val nextSpeedDistance: Float = 0f,
    val nextSpeedDistanceVisible: Float = 0f,
    val visibleVitesseVoie: Float = 0f,
    val decreaseSpeed: Float = 0f,
    val increaseSpeed: Float = 0f,
    val maDistance: Float = 0f,
    val coefFreinage: Float = 0f,
    val sZone: Float = 0f,
    val pantographEmergency: Float = 0f,
    val acq: Float = 0f,
    val acqBtn: Float = 0f,
    val acqAnim: Float = 0f,
    val messageType: Float = 0f,
    val messageTechnique: Float = 0f,
    val mode: Float = 0f,
    val us: Float = 0f,
    val mesr: Float = 0f,
    val stm: Float = 0f,
    val uh: Float = 0f,
    val sounds: Sounds,
)

@Serializable
data class Target(
    val distance: Float = 0f,
    val speed: Float = 0f,
)

@Serializable
data class Cursor(
    val limitZone: Float = 0f,
    val limitZoneVisible: Float = 0f,
    val white: Float = 0f,
    val gray: Float = 0f,
    val yellow: Float = 0f,
    val orange: Float = 0f,
    val red: Float = 0f,
    val sr: Float = 0f,
    val srVisible: Float = 0f,
    val releaseSpeed: Float = 0f,
)

@Serializable
data class Sounds(
    val sound1: Float = 0f,
    val sound2: Float = 0f,
    val warning1: Float = 0f,
    val warning2: Float = 0f,
    val warning3: Float = 0f,
)

@Serializable
data class Traction(
    val current: Float = 0f,
    val ammeter: Float = 0f,
    val regulator: Float = 0f,
    val zLiCou: Float = 0f,
    val reverser: Float = 0f,
    val inverter: Float = 0f,
    val simpleChangeDirection: Float = 0f,
    val inputDisabler: Float = 0f,
    val dynamicBrake: Float = 0f,
    val trainBrakeControl: Double = 0.0,
    val pmlFreinageSouris: Float = 0f,
    val pmlSerrageFrein: Float = 0f,
    val pmlDesserrageFrein: Float = 0f,
    val mpf: Float = 0f,
    val boutonNeutre: Float = 0f,
    val neutre: Float = 0f,
    val voyantNeutre: Float = 0f,
    val pmlTemoinTraction: Float = 0f,
    val pmlManipTraction: Float = 0f,
    val pmlDJinput: Float = 0f,
    val djRearm: Float = 0f,
    val djRelais: Float = 0f,
    val djInter: Float = 0f,
    val pmlVI: Float = 0f,
    val diez: Float = 0f,
    val viC: Float = 0f,
    val viD: Float = 0f,
    val viU: Float = 0f,
)

@Serializable
data class Brakes(
    val emergency: Float = 0f,
    val emergencySound: Float = 0f,
    val bpUrg: Float = 0f,
    val urg: Float = 0f,
    val bpev: Float = 0f,
    val wipers: Float = 0f,
    val handBrake: Float = 0f,
    val pressures: Pressures,
)

@Serializable
data class Pressures(
    val mainReservoir: Double = 0.0,
    val brakePipe: Double = 0.0,
    val equalizingReservoir: Float = 0f,
    val cylinder: Double = 0.0,
    val fief: Float = 0f,
    val pmlCG: Float = 0f,
    val cp: Float = 0f,
    val cgAnim: Float = 0f,
    val cfAnim: Float = 0f,
    val cf2Anim: Float = 0f,
    val re: Float = 0f,
    val reAnim: Float = 0f,
)

@Serializable
data class Doors(
    val selector: Float = 0f,
    val lock: Float = 0f,
    val bpPorte: Float = 0f,
    val voyantPorte: Float = 0f,
    val coachId: Float = 0f,
    val left: Left,
    val right: Right,
    val soundClose: Float = 0f,
)

@Serializable
data class Left(
    val interlock: Float = 0f,
    val command: Float = 0f,
    val indicator: Float = 0f,
)

@Serializable
data class Right(
    val interlock: Float = 0f,
    val command: Float = 0f,
    val indicator: Float = 0f,
)

@Serializable
data class Pantograph(
    val control: Float = 0f,
    val arm: Float = 0f,
    val type: Float = 0f,
    val select: Float = 0f,
    val zpt: Float = 0f,
    val forwardControl: Float = 0f,
    val backControl: Float = 0f,
    val section: Float = 0f,
    val ebp: Float = 0f,
    val emergency: Float = 0f,
    val voltage: Float = 0f,
    val voltmeter: Float = 0f,
    val voltmeterAnimation: Double = 0.0,
)

@Serializable
data class Lights(
    val headlights: Float = 0f,
    val main: Float = 0f,
    val annulFanaux: Float = 0f,
    val projectors: Float = 0f,
    val lowProjectors: Float = 0f,
    val cab: Float = 0f,
    val reading: Float = 0f,
    val voletAirNeuf: Float = 0f,
    val rheostatEclairage1: Float = 0f,
    val rheostatEclairage2: Float = 0f,
    val rheostatEclairage3: Float = 0f,
)

@Serializable
data class Sounds2(
    val motor: Double = 0.0,
    val traction: Float = 0f,
    val horn: Float = 0f,
    val bell: Float = 0f,
    val pmlKlaxonAcq: Float = 0f,
    val bpacsf: Float = 0f,
    val buzz: Float = 0f,
    val beepbeep: Float = 0f,
    val bipAlerte: Float = 0f,
    val bipSignal: Float = 0f,
    val lampeLSSF: Float = 0f,
    val purge: Float = 0f,
    val fdj: Float = 0f,
    val fdjExternal: Float = 0f,
    val mpj: Float = 0f,
    val mpjExternal: Float = 0f,
    val vtmt1: Float = 0f,
    val vtmt2: Float = 0f,
    val vtmt2External: Float = 0f,
    val cpr: Float = 0f,
)

@Serializable
data class Systems(
    val initialized: Float = 0f,
    val startup: Float = 0f,
    val pmlStartup: Float = 0f,
    val engineStart: Float = 0f,
    val sander: Float = 0f,
    val compresseur: Float = 0f,
    val compresseurAuxiliaire: Float = 0f,
    val spark: Float = 0f,
    val attelage: Float = 0f,
    val annulationMaintienService: Float = 0f,
    val maintienService: Float = 0f,
    val bpMts: Float = 0f,
    val pmlOrdi: Float = 0f,
    val paresoleil: Float = 0f,
    val pmlKVB: Float = 0f,
    val vtmt1: Float = 0f,
    val vtmt2: Float = 0f,
    val vtmt3: Float = 0f,
    val clock: Clock,
    val vacma: Vacma,
    val cabActive: Float = 0f,
    val tilt: Tilt,
    val aws: Aws,
)

@Serializable
data class Clock(
    val hd: Float = 0f,
    val hu: Float = 0f,
    val md: Float = 0f,
    val mu: Float = 0f,
    val sd: Float = 0f,
    val su: Float = 0f,
)

@Serializable
data class Vacma(
    val commande: Float = 0f,
    val klaxon: Float = 0f,
    val sonnerie: Float = 0f,
    val inter: Float = 0f,
    val release: Float = 0f,
)

@Serializable
data class Tilt(
    val isolate: Float = 0f,
    val time: Float = 0f,
)

@Serializable
data class Aws(
    val reset: Float = 0f,
    val warningCount: Float = 0f,
    val clearCount: Float = 0f,
    val aws: Float = 0f,
)

@Serializable
data class Indicators(
    val bsi: Float = 0f,
    val dj: Float = 0f,
    val cbm: Float = 0f,
    val lsGR: Float = 0f,
    val authDj: Float = 0f,
    val fep: Float = 0f,
    val fep2: Float = 0f,
    val frvAn: Float = 0f,
    val tvmFault: Float = 0f,
    val sal: Float = 0f,
    val bpSos: Float = 0f,
    val temoinSal: Float = 0f,
    val sosKvb: Float = 0f,
    val sosVac: Float = 0f,
    val sosRso: Float = 0f,
    val sosTest: Float = 0f,
    val sos: Float = 0f,
    val sosState: Float = 0f,
    val fu: Float = 0f,
)

@Serializable
data class Dmi(
    val ertms: Float = 0f,
    val power: Float = 0f,
    val f1: Float = 0f,
    val f2: Float = 0f,
    val f3: Float = 0f,
    val f4: Float = 0f,
    val f6: Float = 0f,
    val f7: Float = 0f,
)

@Serializable
data class Siac(
    val brake: Float = 0f,
    @SerialName("A") val a: Float = 0f,
    @SerialName("E") val e: Float = 0f,
    @SerialName("K") val k: Float = 0f,
    @SerialName("S") val s: Float = 0f,
    @SerialName("M") val m: Float = 0f,
    @SerialName("TRI") val tri: Float = 0f,
    @SerialName("VAL") val valField: Float = 0f,
)
