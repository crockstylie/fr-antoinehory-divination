package fr.antoinehory.divination.domain.divination.charms

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * The 4 interactive spatial mat geometries for Charm Casting.
 */
enum class CharmMatType {
    SELF_CONCENTRIC,
    TIMELINE_BANDS,
    LIFE_QUADRANTS,
    ZODIAC_WHEEL_12
}

/**
 * Deterministic mat zones across all 4 Charm Casting mats (`CHARM_CASTING_TIRAGES_ET_SYNTHESE.md`).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class CharmMatZone(
    val matType: CharmMatType?,
    val weight: Int
) {
    // 1. Self Concentric
    SELF_HEART(CharmMatType.SELF_CONCENTRIC, 3),
    SELF_ACTIVE(CharmMatType.SELF_CONCENTRIC, 2),
    SELF_PERIPHERY(CharmMatType.SELF_CONCENTRIC, 1),

    // 2. Timeline Bands
    TIMELINE_PAST(CharmMatType.TIMELINE_BANDS, 2),
    TIMELINE_PRESENT(CharmMatType.TIMELINE_BANDS, 3),
    TIMELINE_FUTURE(CharmMatType.TIMELINE_BANDS, 2),

    // 3. Life Quadrants (+ Center synthesis)
    QUADRANT_CENTER(CharmMatType.LIFE_QUADRANTS, 3),
    QUADRANT_HEART(CharmMatType.LIFE_QUADRANTS, 2),
    QUADRANT_WORK(CharmMatType.LIFE_QUADRANTS, 2),
    QUADRANT_ENERGY(CharmMatType.LIFE_QUADRANTS, 2),
    QUADRANT_SPIRIT(CharmMatType.LIFE_QUADRANTS, 2),

    // 4. Zodiac Wheel (12 Houses, 30° each)
    HOUSE_1(CharmMatType.ZODIAC_WHEEL_12, 3),
    HOUSE_2(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_3(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_4(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_5(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_6(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_7(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_8(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_9(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_10(CharmMatType.ZODIAC_WHEEL_12, 3),
    HOUSE_11(CharmMatType.ZODIAC_WHEEL_12, 2),
    HOUSE_12(CharmMatType.ZODIAC_WHEEL_12, 2),

    // Shared Off-Mat zone
    OUTSIDE(null, 0);

    companion object {
        fun fromName(name: String?): CharmMatZone? =
            if (name == null) null else entries.firstOrNull { it.name == name }

        fun zonesForMat(matType: CharmMatType): List<CharmMatZone> = when (matType) {
            CharmMatType.SELF_CONCENTRIC -> listOf(SELF_HEART, SELF_ACTIVE, SELF_PERIPHERY, OUTSIDE)
            CharmMatType.TIMELINE_BANDS -> listOf(TIMELINE_PAST, TIMELINE_PRESENT, TIMELINE_FUTURE, OUTSIDE)
            CharmMatType.LIFE_QUADRANTS -> listOf(
                QUADRANT_CENTER,
                QUADRANT_HEART,
                QUADRANT_WORK,
                QUADRANT_ENERGY,
                QUADRANT_SPIRIT,
                OUTSIDE
            )
            CharmMatType.ZODIAC_WHEEL_12 -> listOf(
                HOUSE_1, HOUSE_2, HOUSE_3, HOUSE_4, HOUSE_5, HOUSE_6,
                HOUSE_7, HOUSE_8, HOUSE_9, HOUSE_10, HOUSE_11, HOUSE_12,
                OUTSIDE
            )
        }

        fun classify(matType: CharmMatType, x: Float, y: Float): CharmMatZone = when (matType) {
            CharmMatType.SELF_CONCENTRIC -> {
                val r = hypot(x, y)
                when {
                    r <= 0.42f -> SELF_HEART
                    r <= 0.78f -> SELF_ACTIVE
                    r <= 1.00f -> SELF_PERIPHERY
                    else -> OUTSIDE
                }
            }
            CharmMatType.TIMELINE_BANDS -> {
                when {
                    abs(x) > 1.05f || abs(y) > 1.05f -> OUTSIDE
                    x < -0.33f -> TIMELINE_PAST
                    x <= 0.33f -> TIMELINE_PRESENT
                    else -> TIMELINE_FUTURE
                }
            }
            CharmMatType.LIFE_QUADRANTS -> {
                val r = hypot(x, y)
                when {
                    r > 1.00f -> OUTSIDE
                    r <= 0.28f -> QUADRANT_CENTER
                    x < 0f && y <= 0f -> QUADRANT_HEART
                    x >= 0f && y <= 0f -> QUADRANT_WORK
                    x < 0f && y > 0f -> QUADRANT_ENERGY
                    else -> QUADRANT_SPIRIT
                }
            }
            CharmMatType.ZODIAC_WHEEL_12 -> {
                val r = hypot(x, y)
                if (r > 1.00f) {
                    OUTSIDE
                } else {
                    val degFromTop = ((atan2(x.toDouble(), -y.toDouble()) * 180.0 / PI) + 360.0) % 360.0
                    val sector = (degFromTop / 30.0).toInt().coerceIn(0, 11)
                    when (sector) {
                        0 -> HOUSE_1
                        1 -> HOUSE_2
                        2 -> HOUSE_3
                        3 -> HOUSE_4
                        4 -> HOUSE_5
                        5 -> HOUSE_6
                        6 -> HOUSE_7
                        7 -> HOUSE_8
                        8 -> HOUSE_9
                        9 -> HOUSE_10
                        10 -> HOUSE_11
                        else -> HOUSE_12
                    }
                }
            }
        }
    }
}

/**
 * The 7 consultation modes for Charm Casting (`CHARM_CASTING_TIRAGES_ET_SYNTHESE.md`):
 * 4 interactive spatial mats + 3 sequential targeted bag draws.
 */
enum class CharmSpreadType(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    val matType: CharmMatType?,
    override val slots: List<SpreadSlot>,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    SELF_CONCENTRIC(
        id = "CHARM_SELF_CONCENTRIC",
        symbolCount = 10, // 9 charms + Signifier Ring
        layoutType = SpreadLayoutType.SPATIAL_MAT,
        matType = CharmMatType.SELF_CONCENTRIC,
        slots = List(10) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.CONTEXT_OR_PRESENT
                    1, 2 -> SlotCategory.RESOURCE_OR_ADVICE
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "charm_slot_mat",
                descriptionResKey = "charm_slot_mat_desc"
            )
        },
        titleResKey = "charm_spread_self_title",
        levelResKey = "charm_spread_self_level",
        descriptionResKey = "charm_spread_self_desc",
        intentionPromptResKey = "charm_intention_self"
    ),
    TIMELINE_BANDS(
        id = "CHARM_TIMELINE_BANDS",
        symbolCount = 7,
        layoutType = SpreadLayoutType.TIMELINE_BANDS,
        matType = CharmMatType.TIMELINE_BANDS,
        slots = List(7) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.PAST_OR_ROOT
                    1 -> SlotCategory.CONTEXT_OR_PRESENT
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "charm_slot_mat",
                descriptionResKey = "charm_slot_mat_desc"
            )
        },
        titleResKey = "charm_spread_timeline_title",
        levelResKey = "charm_spread_timeline_level",
        descriptionResKey = "charm_spread_timeline_desc",
        intentionPromptResKey = "charm_intention_timeline"
    ),
    LIFE_QUADRANTS(
        id = "CHARM_LIFE_QUADRANTS",
        symbolCount = 9,
        layoutType = SpreadLayoutType.LIFE_QUADRANTS,
        matType = CharmMatType.LIFE_QUADRANTS,
        slots = List(9) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.CONTEXT_OR_PRESENT
                    1, 2 -> SlotCategory.RESOURCE_OR_ADVICE
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "charm_slot_mat",
                descriptionResKey = "charm_slot_mat_desc"
            )
        },
        titleResKey = "charm_spread_quadrants_title",
        levelResKey = "charm_spread_quadrants_level",
        descriptionResKey = "charm_spread_quadrants_desc",
        intentionPromptResKey = "charm_intention_quadrants"
    ),
    ZODIAC_WHEEL_12(
        id = "CHARM_ZODIAC_WHEEL_12",
        symbolCount = 12,
        layoutType = SpreadLayoutType.ASTRO_WHEEL_12,
        matType = CharmMatType.ZODIAC_WHEEL_12,
        slots = List(12) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.CONTEXT_OR_PRESENT
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "charm_slot_mat",
                descriptionResKey = "charm_slot_mat_desc"
            )
        },
        titleResKey = "charm_spread_zodiac_title",
        levelResKey = "charm_spread_zodiac_level",
        descriptionResKey = "charm_spread_zodiac_desc",
        intentionPromptResKey = "charm_intention_zodiac"
    ),
    BAG_THREE(
        id = "CHARM_BAG_THREE",
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        matType = null,
        slots = listOf(
            SpreadSlot(0, SlotCategory.CONTEXT_OR_PRESENT, "charm_slot_bag_1_title", "charm_slot_bag_1_desc"),
            SpreadSlot(1, SlotCategory.OBSTACLE_OR_CAUTION, "charm_slot_bag_2_title", "charm_slot_bag_2_desc"),
            SpreadSlot(2, SlotCategory.RESOURCE_OR_ADVICE, "charm_slot_bag_3_title", "charm_slot_bag_3_desc")
        ),
        titleResKey = "charm_spread_bag_3_title",
        levelResKey = "charm_spread_bag_3_level",
        descriptionResKey = "charm_spread_bag_3_desc",
        intentionPromptResKey = "charm_intention_bag_3"
    ),
    BAG_FIVE(
        id = "CHARM_BAG_FIVE",
        symbolCount = 5,
        layoutType = SpreadLayoutType.CROSS_5,
        matType = null,
        slots = listOf(
            SpreadSlot(0, SlotCategory.CONTEXT_OR_PRESENT, "charm_slot_bag_5_1_title", "charm_slot_bag_5_1_desc"),
            SpreadSlot(1, SlotCategory.OBSTACLE_OR_CAUTION, "charm_slot_bag_5_2_title", "charm_slot_bag_5_2_desc"),
            SpreadSlot(2, SlotCategory.RESOURCE_OR_ADVICE, "charm_slot_bag_5_3_title", "charm_slot_bag_5_3_desc"),
            SpreadSlot(3, SlotCategory.PAST_OR_ROOT, "charm_slot_bag_5_4_title", "charm_slot_bag_5_4_desc"),
            SpreadSlot(4, SlotCategory.OUTCOME_OR_SYNTHESIS, "charm_slot_bag_5_5_title", "charm_slot_bag_5_5_desc")
        ),
        titleResKey = "charm_spread_bag_5_title",
        levelResKey = "charm_spread_bag_5_level",
        descriptionResKey = "charm_spread_bag_5_desc",
        intentionPromptResKey = "charm_intention_bag_5"
    ),
    BAG_SEVEN(
        id = "CHARM_BAG_SEVEN",
        symbolCount = 7,
        layoutType = SpreadLayoutType.ODIN_6_PLUS_1,
        matType = null,
        slots = listOf(
            SpreadSlot(0, SlotCategory.CONTEXT_OR_PRESENT, "charm_slot_bag_7_1_title", "charm_slot_bag_7_1_desc"),
            SpreadSlot(1, SlotCategory.PAST_OR_ROOT, "charm_slot_bag_7_2_title", "charm_slot_bag_7_2_desc"),
            SpreadSlot(2, SlotCategory.OBSTACLE_OR_CAUTION, "charm_slot_bag_7_3_title", "charm_slot_bag_7_3_desc"),
            SpreadSlot(3, SlotCategory.RESOURCE_OR_ADVICE, "charm_slot_bag_7_4_title", "charm_slot_bag_7_4_desc"),
            SpreadSlot(4, SlotCategory.RESOURCE_OR_ADVICE, "charm_slot_bag_7_5_title", "charm_slot_bag_7_5_desc"),
            SpreadSlot(5, SlotCategory.OBSTACLE_OR_CAUTION, "charm_slot_bag_7_6_title", "charm_slot_bag_7_6_desc"),
            SpreadSlot(6, SlotCategory.OUTCOME_OR_SYNTHESIS, "charm_slot_bag_7_7_title", "charm_slot_bag_7_7_desc")
        ),
        titleResKey = "charm_spread_bag_7_title",
        levelResKey = "charm_spread_bag_7_level",
        descriptionResKey = "charm_spread_bag_7_desc",
        intentionPromptResKey = "charm_intention_bag_7"
    );

    override val system: DivinationSystem get() = DivinationSystem.CHARM_CASTING

    val isSpatialCast: Boolean
        get() = matType != null

    companion object {
        fun fromId(id: String): CharmSpreadType? = entries.firstOrNull { it.id == id }
    }
}
