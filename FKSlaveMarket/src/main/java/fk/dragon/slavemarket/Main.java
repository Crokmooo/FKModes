package fk.dragon.slavemarket;

import fk.dragon.uhc.commands.UhcCommand;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Ajoute le mode Slave Market à FKUHC. */
public class Main extends JavaPlugin {

    private SlaveMarketMode mode;

    @Override
    public void onEnable() {
        fk.dragon.uhc.Main uhc = fk.dragon.uhc.Main.getInstance();
        uhc.getSettings().addDefaults(YamlConfiguration.loadConfiguration(
                new InputStreamReader(getResource("reglages.yml"), StandardCharsets.UTF_8)));
        mode = new SlaveMarketMode(uhc, new Places(this));
        uhc.getModes().register(mode);
        register("bid", new BidCommand(uhc, mode));
        register("market", new MarketCommand(uhc, mode));
        Bukkit.getPluginManager().registerEvents(new MarketListener(this, mode), this);
        Bukkit.getScheduler().runTaskTimer(this, mode::tick, 20, 20);
    }

    @Override
    public void onDisable() {
        if (mode != null) {
            mode.stop(true);
            fk.dragon.uhc.Main.getInstance().getModes().unregister(mode);
        }
    }

    private void register(String name, UhcCommand command) {
        getCommand(name).setExecutor(command);
        getCommand(name).setTabCompleter(command);
    }
}
