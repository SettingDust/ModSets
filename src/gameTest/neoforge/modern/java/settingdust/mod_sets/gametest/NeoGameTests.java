package settingdust.mod_sets.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

@Mod("mod_sets_gametest")
public final class NeoGameTests {
    public NeoGameTests(IEventBus bus) {
        DeferredRegister<Consumer<GameTestHelper>> tests = DeferredRegister.create(Registries.TEST_FUNCTION, "mod_sets_gametest");
        tests.register("version_adapter_creates_minecraft_identifiers", () -> helper -> {
            ModSetsGameTestCases.checkModernVersionAdapter();
            helper.succeed();
        });
        tests.register("legacy_rule_migration_preserves_first_backup", () -> helper -> {
            ModSetsGameTestCases.legacyRuleMigrationPreservesFirstBackup();
            helper.succeed();
        });
        tests.register("choice_rejects_overlap_and_accepts_disjoint_targets", () -> helper -> {
            ModSetsGameTestCases.choiceRejectsOverlapAndAcceptsDisjointTargets();
            helper.succeed();
        });
        tests.register(bus);
    }
}
