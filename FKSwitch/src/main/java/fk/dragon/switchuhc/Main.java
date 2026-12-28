package fk.dragon.switchuhc;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Ajoute le mode Switch à FKUHC. */
public class Main extends JavaPlugin {

    private SwitchMode mode;

    @Override
    public void onEnable() {
        fk.dragon.uhc.Main uhc = fk.dragon.uhc.Main.getInstance();
        uhc.getSettings().addDefaults(YamlConfiguration.loadConfiguration(
                new InputStreamReader(getResource("reglages.yml"), StandardCharsets.UTF_8)));
        mode = new SwitchMode(uhc);
        uhc.getModes().register(mode);
        Bukkit.getPluginManager().registerEvents(new SwitchListener(mode), this);
    }

    @Override
    public void onDisable() {
        if (mode != null) {
            fk.dragon.uhc.Main.getInstance().getModes().unregister(mode);
        }
    }
}
