package settingdust.mod_sets.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import settingdust.mod_sets.util.MinecraftVersion;

public class ModSetsGameTests {
    @GameTest
    public void versionAdapterCreatesMinecraftIdentifiers(GameTestHelper helper) {
        String version = System.getProperty("modsets.gametest.minecraft");
        ModSetsGameTestCases.versionAdapterCreatesMinecraftIdentifiers(version, MinecraftVersion.V261);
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
