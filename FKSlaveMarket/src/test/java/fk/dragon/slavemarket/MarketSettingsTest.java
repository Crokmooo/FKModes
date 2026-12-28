package fk.dragon.slavemarket;

import fk.dragon.uhc.config.Settings;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class MarketSettingsTest {

    @Test
    public void defaultsAndProblems() {
        YamlConfiguration config = new YamlConfiguration();
        config.setDefaults(new YamlConfiguration());
        Settings uhc = new Settings(() -> config, () -> { });
        uhc.addDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/reglages.yml"), StandardCharsets.UTF_8)));
        MarketSettings settings = new MarketSettings(uhc);
        assertEquals(64, settings.getBudget());
        assertEquals(20, settings.getDuration());
        assertEquals(5, settings.getExtension());
        assertFalse(settings.keepsDiamonds());

        assertNotNull(settings.getProblem(1, 10));
        assertNotNull(settings.getProblem(3, 3));
        assertNull(settings.getProblem(2, 10));
        uhc.set(MarketSettings.MAX_SIZE, 4);
        assertNotNull(settings.getProblem(2, 10));
        assertNull(settings.getProblem(3, 10));
        uhc.set(MarketSettings.RANDOM_BUYERS, true);
        assertNull(settings.getProblem(0, 10));
        assertNotNull(settings.getProblem(0, 4));
    }
}
