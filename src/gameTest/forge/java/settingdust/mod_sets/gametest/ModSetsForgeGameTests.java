package settingdust.mod_sets.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import settingdust.mod_sets.util.MinecraftVersion;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;

@Mod("mod_sets_gametest")
@GameTestHolder("mod_sets_gametest")
@PrefixGameTestTemplate(false)
public final class ModSetsForgeGameTests {
    public ModSetsForgeGameTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("results.xml")));
    }

    @GameTest(template = "empty")
    public static void versionAdapterCreatesMinecraftIdentifiers(GameTestHelper helper) {
        ModSetsGameTestCases.versionAdapterCreatesMinecraftIdentifiers("1.20.1", MinecraftVersion.V1201);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void legacyRuleMigrationPreservesFirstBackup(GameTestHelper helper) {
        ModSetsGameTestCases.legacyRuleMigrationPreservesFirstBackup();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void choiceRejectsOverlapAndAcceptsDisjointTargets(GameTestHelper helper) {
        ModSetsGameTestCases.choiceRejectsOverlapAndAcceptsDisjointTargets();
        helper.succeed();
    }
}
