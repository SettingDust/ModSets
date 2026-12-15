package settingdust.mod_sets.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class ModSetsGameTests {
    @GameTest
    public void versionAdapterCreatesMinecraftIdentifiers(GameTestHelper helper) {
        ModSetsGameTestCases.checkModernVersionAdapter();
        helper.succeed();
    }

    @GameTest
    public void legacyRuleMigrationPreservesFirstBackup(GameTestHelper helper) {
        ModSetsGameTestCases.legacyRuleMigrationPreservesFirstBackup();
        helper.succeed();
    }

    @GameTest
    public void choiceRejectsOverlapAndAcceptsDisjointTargets(GameTestHelper helper) {
        ModSetsGameTestCases.choiceRejectsOverlapAndAcceptsDisjointTargets();
        helper.succeed();
    }
}
