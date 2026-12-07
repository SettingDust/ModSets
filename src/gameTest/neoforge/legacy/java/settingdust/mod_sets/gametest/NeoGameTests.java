package settingdust.mod_sets.gametest;

import net.minecraft.gametest.framework.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import settingdust.mod_sets.util.MinecraftVersion;

import java.io.File;
import javax.xml.parsers.ParserConfigurationException;

@Mod("mod_sets_gametest")
@GameTestHolder("mod_sets_gametest")
@PrefixGameTestTemplate(false)
public final class NeoGameTests {
    public NeoGameTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("results.xml")));
    }

    @GameTest(template = "empty")
    public static void versionAdapterCreatesMinecraftIdentifiers(GameTestHelper helper) {
        ModSetsGameTestCases.versionAdapterCreatesMinecraftIdentifiers("1.21.1", MinecraftVersion.V1211);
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
