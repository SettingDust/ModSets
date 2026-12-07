package settingdust.mod_sets.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import settingdust.mod_sets.util.MinecraftVersion;

public class ModSetsGameTests {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void versionAdapterCreatesMinecraftIdentifiers(GameTestHelper helper) {
        String version = System.getProperty("modsets.gametest.minecraft");
        ModSetsGameTestCases.versionAdapterCreatesMinecraftIdentifiers(version, version.equals("1.20.1") ? MinecraftVersion.V1201 : MinecraftVersion.V1211);
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void legacyRuleMigrationPreservesFirstBackup(GameTestHelper helper) {
        ModSetsGameTestCases.legacyRuleMigrationPreservesFirstBackup();
        helper.succeed();
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void choiceRejectsOverlapAndAcceptsDisjointTargets(GameTestHelper helper) {
        ModSetsGameTestCases.choiceRejectsOverlapAndAcceptsDisjointTargets();
        helper.succeed();
    }
}
