package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.KitListMenu;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.menu.ModeMenu;
import fk.dragon.uhc.player.KitCollection;
import fk.dragon.uhc.util.ItemBuilder;
import fk.dragon.uhc.util.Text;
import org.bukkit.Material;

import java.util.Collections;
import java.util.function.IntPredicate;

/** Réglages du Taupe Gun. */
class TaupeGunMenu extends Menu {

    private static final int MINUTE = 60;
    private static final int MAX_GROUP_SIZE = 10;
    private static final int MAX_SUPERS = 10;

    private final TaupeSettings settings;
    private final KitCollection kits;

    TaupeGunMenu(Main uhc, TaupeSettings settings, KitCollection kits) {
        super(uhc, "§6Config > §cTaupe Gun", 54);
        this.settings = settings;
        this.kits = kits;
    }

    @Override
    protected void render() {
        glass(14, BORDER);
        backButton(BACK_SLOT, new ModeMenu(plugin));
        button(RESET_SLOT, ItemBuilder.of(Material.EMPTY_MAP).name("§7Remettre les paramètres par §4défaut"),
                player -> {
                    if (plugin.getTeams().canEdit(player)) {
                        plugin.getSettings().reset(Collections.singleton(TaupeSettings.ROOT));
                    }
                });
        renderMoles();
        renderSupers();
        button(40, ItemBuilder.of(Material.CHEST).name("§7Gestion des §eKits de taupe")
                        .lore("§7Actuel §8:§e " + kits.getNames().size(), "§7Un kit au hasard avec §c/claim"),
                player -> new KitListMenu(plugin, "§cTaupe Gun §6> §eKits", kits, this).open(player));
        String problem = settings.getProblem();
        if (problem != null) {
            item(49, ItemBuilder.of(Material.BARRIER).name("§cLancement impossible").lore("§7" + problem).build());
        }
    }

    private void renderMoles() {
        boolean perTeam = settings.isPerTeam();
        toggle(19, ItemBuilder.of(perTeam ? Material.BANNER : Material.EYE_OF_ENDER, perTeam ? 1 : 0)
                .name("§7Tirage des §ctaupes")
                .lore(perTeam ? "§aDans chaque équipe" : "§6Au hasard parmi tous les joueurs"), TaupeSettings.PER_TEAM);
        // Il doit rester au moins un joueur qui n'est pas une taupe.
        int max = Math.max(1, (perTeam ? plugin.getSettings().getTeamSize() : plugin.getSettings().getInt("slot_max")) - 1);
        changer(21, ItemBuilder.of(Material.RABBIT_HIDE).amount(settings.getMoles())
                        .name("§7Nombre de §ctaupes").lore((perTeam ? "§7Par équipe : §c" : "§7Au total : §c")
                                + settings.getMoles()),
                increase -> plugin.getSettings().change(settings.getMolesPath(), increase, 1, max));
        time(23, ItemBuilder.of(Material.WATCH).name("§7Tirage des §ctaupes"),
                TaupeSettings.DRAW_TIME, "§c");
        int size = settings.getGroupSize();
        changer(25, ItemBuilder.of(Material.LEASH).amount(size).name("§7Équipes de §ctaupes")
                .lore(size == 0 ? "§7Toutes les taupes ensemble" : "§7Taupes par équipe : §c" + size), delta -> {
                    // Un groupe d'une seule taupe n'a pas d'intérêt : on passe directement de "ensemble" à 2.
                    int step = size == 0 && delta > 0 || size == 2 && delta < 0 ? delta * 2 : delta;
                    return plugin.getSettings().change(TaupeSettings.GROUP_SIZE, step, 0, MAX_GROUP_SIZE);
                });
    }

    private void renderSupers() {
        toggle(29, ItemBuilder.of(Material.NETHER_STAR).name("§4Super-taupes")
                .lore(Text.state(settings.hasSuperMoles()), "§7Une taupe qui doit gagner seule")
                .glow(settings.hasSuperMoles()), TaupeSettings.SUPER);
        changer(31, ItemBuilder.of(Material.REDSTONE).amount(settings.getSuperMoles())
                        .name("§7Nombre de §4super-taupes").lore("§7Au total : §4" + settings.getSuperMoles()),
                delta -> plugin.getSettings().change(TaupeSettings.SUPER_COUNT, delta, 1, MAX_SUPERS));
        time(33, ItemBuilder.of(Material.WATCH).name("§7Tirage des §4super-taupes"),
                TaupeSettings.SUPER_DRAW_TIME, "§4");
    }

    private void toggle(int slot, ItemBuilder item, String path) {
        button(slot, item, player -> {
            if (plugin.getTeams().canEdit(player)) {
                plugin.getSettings().toggle(path);
            }
        });
    }

    private void time(int slot, ItemBuilder item, String path, String color) {
        int seconds = plugin.getSettings().getSeconds(path);
        changer(slot, item.lore("§7Au bout de : " + color + Text.duration(seconds)), delta -> {
            if (seconds + delta * MINUTE < MINUTE) {
                return false;
            }
            plugin.getSettings().setSeconds(path, seconds + delta * MINUTE);
            return true;
        });
    }

    /** Clic gauche pour augmenter, clic droit pour diminuer. L'action renvoie false si la limite est atteinte. */
    private void changer(int slot, ItemBuilder item, IntPredicate action) {
        button(slot, item, (player, rightClick) -> {
            if (plugin.getTeams().canEdit(player) && !action.test(rightClick ? -1 : 1)) {
                refuse(player);
            }
        });
    }
}
