package fk.dragon.taupegun;

import fk.dragon.uhc.commands.UhcCommand;
import fk.dragon.uhc.player.KitCollection;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Ajoute le mode Taupe Gun à FKUHC. */
public class Main extends JavaPlugin {

    private TaupeGunMode mode;

    @Override
    public void onEnable() {
        fk.dragon.uhc.Main uhc = fk.dragon.uhc.Main.getInstance();
        uhc.getSettings().addDefaults(YamlConfiguration.loadConfiguration(
                new InputStreamReader(getResource("reglages.yml"), StandardCharsets.UTF_8)));
        mode = new TaupeGunMode(uhc);
        if (!mode.getKits().exists()) {
            addDefaultKits(mode.getKits());
        }
        uhc.getModes().register(mode);
        register("t", new MoleChatCommand(uhc, mode));
        register("claim", new ClaimCommand(uhc, mode));
        register("reveal", new RevealCommand(uhc, mode));
    }

    @Override
    public void onDisable() {
        if (mode != null) {
            fk.dragon.uhc.Main.getInstance().getModes().unregister(mode);
        }
    }

    private void register(String name, UhcCommand command) {
        getCommand(name).setExecutor(command);
        getCommand(name).setTabCompleter(command);
    }

    private static void addDefaultKits(KitCollection kits) {
        ItemStack bow = new ItemStack(Material.BOW);
        bow.addUnsafeEnchantment(Enchantment.ARROW_DAMAGE, 2);
        kits.add("Archer", Material.BOW, bow, new ItemStack(Material.ARROW, 32));
        kits.add("Artificier", Material.TNT, new ItemStack(Material.TNT, 8), new ItemStack(Material.FLINT_AND_STEEL));
        kits.add("Ender", Material.ENDER_PEARL,
                new ItemStack(Material.ENDER_PEARL, 4), new ItemStack(Material.GOLDEN_APPLE));
        kits.add("Alchimiste", Material.POTION,
                splash(16388), splash(16394), splash(16396));
    }

    /** Potion jetable : 16388 poison, 16394 lenteur, 16396 dégâts. */
    private static ItemStack splash(int data) {
        return new ItemStack(Material.POTION, 1, (short) data);
    }
}
