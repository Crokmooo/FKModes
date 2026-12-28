package fk.dragon.switchuhc;

import fk.dragon.uhc.config.Settings;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SwitchSettingsTest {

    private Settings uhc;
    private SwitchSettings settings;

    @Before
    public void setUp() {
        YamlConfiguration config = new YamlConfiguration();
        config.setDefaults(new YamlConfiguration());
        uhc = new Settings(() -> config, () -> { });
        uhc.addDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/reglages.yml"), StandardCharsets.UTF_8)));
        uhc.set("game_type", 2);
        settings = new SwitchSettings(uhc);
    }

    @Test
    public void defaults() {
        assertEquals(1, settings.getPlayers());
        assertTrue(settings.teleports());
        assertFalse(settings.swapsInventories());
        assertNull(settings.getProblem());
    }

    @Test
    public void remainingTime() {
        assertEquals(30 * 60, settings.getRemaining(0));
        assertEquals(0, settings.getRemaining(30 * 60));
        assertEquals(15 * 60 - 1, settings.getRemaining(30 * 60 + 1));
        assertEquals(0, settings.getRemaining(45 * 60));
        assertEquals(0, settings.getRemaining(60 * 60));
        uhc.setSeconds(SwitchSettings.END, 50 * 60);
        assertEquals(0, settings.getRemaining(45 * 60));
        assertEquals(SwitchSettings.NEVER, settings.getRemaining(45 * 60 + 1));
        assertEquals(SwitchSettings.NEVER, settings.getRemaining(60 * 60));
    }

    @Test
    public void refusesUnplayableSettings() {
        uhc.set(SwitchSettings.PLAYERS, 2);
        assertNotNull(settings.getProblem());
        uhc.set("game_type", 3);
        assertNull(settings.getProblem());
        uhc.setSeconds(SwitchSettings.END, 20 * 60);
        assertNotNull(settings.getProblem());
        uhc.setSeconds(SwitchSettings.END, 30 * 60);
        assertNull(settings.getProblem());
        uhc.set("game_type", 1);
        assertNotNull(settings.getProblem());
    }
}
