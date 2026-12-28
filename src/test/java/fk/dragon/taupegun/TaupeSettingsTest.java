package fk.dragon.taupegun;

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

public class TaupeSettingsTest {

    private Settings uhc;
    private TaupeSettings settings;

    @Before
    public void setUp() {
        YamlConfiguration config = new YamlConfiguration();
        config.setDefaults(new YamlConfiguration());
        uhc = new Settings(() -> config, () -> { });
        uhc.addDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/reglages.yml"), StandardCharsets.UTF_8)));
        uhc.set("game_type", 3);
        settings = new TaupeSettings(uhc);
    }

    @Test
    public void defaults() {
        assertTrue(settings.isPerTeam());
        assertEquals(1, settings.getMoles());
        assertEquals(0, settings.getGroupSize());
        assertEquals(20 * 60, settings.getDrawTime());
        assertFalse(settings.hasSuperMoles());
        assertEquals(1, settings.getSuperMoles());
        assertEquals(30 * 60, settings.getSuperDrawTime());
        assertNull(settings.getProblem());
    }

    @Test
    public void refusesUnplayableSettings() {
        uhc.set("game_type", 2);
        assertNotNull(settings.getProblem());
        uhc.set("game_type", 3);
        uhc.set(TaupeSettings.MOLES_PER_TEAM, 3);
        assertNotNull(settings.getProblem());
        uhc.set(TaupeSettings.PER_TEAM, false);
        assertNull(settings.getProblem());
        assertEquals(4, settings.getMoles());
        uhc.setSeconds(TaupeSettings.DRAW_TIME, 30 * 60);
        assertNull(settings.getProblem());
        uhc.set(TaupeSettings.SUPER, true);
        assertNotNull(settings.getProblem());
    }
}
