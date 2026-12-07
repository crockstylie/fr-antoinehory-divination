package fr.antoinehory.divination.domain.divination.codex

import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyCodexProvider
import fr.antoinehory.divination.domain.divination.astrology.AstrologyCodexProvider
import fr.antoinehory.divination.domain.divination.charms.CharmCodexProvider
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyCodexProvider
import fr.antoinehory.divination.domain.divination.kaucim.KauCimCodexProvider
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyCodexProvider
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.NumerologyCodexProvider
import fr.antoinehory.divination.domain.divination.runes.RuneCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotCodexProvider
import fr.antoinehory.divination.domain.divination.yijing.YiJingCodexProvider
import javax.inject.Inject

/**
 * Pure Kotlin use case returning the encyclopedic [OracleCodexCatalog] for a [DivinationSystem].
 * New divination systems (D1–D9) register their catalog builders here cleanly.
 */
class GetOracleCodexCatalogUseCase @Inject constructor() {

    operator fun invoke(system: DivinationSystem): OracleCodexCatalog = when (system) {
        DivinationSystem.RUNES -> RuneCodexProvider.buildCatalog()
        DivinationSystem.TAROT -> TarotCodexProvider.buildCatalog()
        DivinationSystem.YIJING -> YiJingCodexProvider.buildCatalog()
        DivinationSystem.LITHOMANCY -> LithomancyCodexProvider.buildCatalog()
        DivinationSystem.CHARM_CASTING -> CharmCodexProvider.buildCatalog()
        DivinationSystem.CONCHYOMANCY -> ConchyomancyCodexProvider.buildCatalog()
        DivinationSystem.ASTRAGALOMANCY -> AstragalomancyCodexProvider.buildCatalog()
        DivinationSystem.KAU_CIM -> KauCimCodexProvider.buildCatalog()
        DivinationSystem.ASTROLOGY -> AstrologyCodexProvider.buildCatalog()
        DivinationSystem.NUMEROLOGY -> NumerologyCodexProvider.buildCatalog()
    }
}
