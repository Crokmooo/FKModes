package fk.dragon.slavemarket;

import fk.dragon.uhc.world.GameWorld;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

/** Emplacements réglés à la main pour une map personnelle. Ils dépendent du serveur, donc pas des templates. */
class Places {

    static final String STAGE = "vente";
    static final String AUDIENCE = "public";
    static final String BUYER = "acheteur";
    private static final String ROOT = "emplacements.";

    private final JavaPlugin plugin;

    Places(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    static String buyerKey(int number) {
        return BUYER + "." + number;
    }

    /** Renvoie false si la position est dans le monde de jeu, qui est supprimé après chaque partie. */
    boolean set(String key, Location location) {
        if (location.getWorld().getName().equals(GameWorld.NAME)) {
            return false;
        }
        String path = ROOT + key;
        plugin.getConfig().set(path + ".monde", location.getWorld().getName());
        plugin.getConfig().set(path + ".x", location.getX());
        plugin.getConfig().set(path + ".y", location.getY());
        plugin.getConfig().set(path + ".z", location.getZ());
        plugin.getConfig().set(path + ".yaw", location.getYaw());
        plugin.getConfig().set(path + ".pitch", location.getPitch());
        plugin.saveConfig();
        return true;
    }

    /** Emplacement réglé, ou null. */
    Location get(String key) {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection(ROOT + key);
        World world = section == null ? null : Bukkit.getWorld(section.getString("monde", ""));
        return world == null ? null : new Location(world, section.getDouble("x"), section.getDouble("y"),
                section.getDouble("z"), (float) section.getDouble("yaw"), (float) section.getDouble("pitch"));
    }

    void reset() {
        plugin.getConfig().set("emplacements", null);
        plugin.saveConfig();
    }

    /** Nombre d'acheteurs placés à la suite, à partir du premier. */
    int countBuyers() {
        int count = 0;
        while (get(buyerKey(count + 1)) != null) {
            count++;
        }
        return count;
    }

    boolean isEmpty() {
        return get(STAGE) == null && get(AUDIENCE) == null && countBuyers() == 0;
    }

    boolean isReadyFor(int buyers) {
        return get(STAGE) != null && get(AUDIENCE) != null && countBuyers() >= buyers;
    }
}
