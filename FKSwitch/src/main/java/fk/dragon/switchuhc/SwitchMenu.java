package fk.dragon.switchuhc;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.menu.ModeMenu;
import fk.dragon.uhc.util.ItemBuilder;
import fk.dragon.uhc.util.Text;
import org.bukkit.Material;

import java.util.Collections;
import java.util.function.IntPredicate;

/** Réglages du Switch. Clic gauche pour augmenter, clic droit pour diminuer. */
class SwitchMenu extends Menu {

    private static final int MINUTE = 60;
    private static final int END_STEP = 5 * MINUTE;

    private final SwitchSettings settings;

    SwitchMenu(Main uhc, SwitchSettings settings) {
        super(uhc, "§6Config > §aSwitch", 54);
        this.settings = settings;
    }

    @Override
    protected void render() {
        glass(5, BORDER);
        backButton(BACK_SLOT, new ModeMenu(plugin));
        button(RESET_SLOT, ItemBuilder.of(Material.EMPTY_MAP).name("§7Remettre les paramètres par §4défaut"),
                player -> {
                    if (plugin.getTeams().canEdit(player)) {
                        plugin.getSettings().reset(Collections.singleton(SwitchSettings.ROOT));
                    }
                });
        changer(20, ItemBuilder.of(Material.WATCH).name("§7Premier §aswitch")
                        .lore("§7Au bout de : §a" + Text.duration(settings.getFirst())),
                delta -> setTime(SwitchSettings.FIRST, settings.getFirst() + delta * MINUTE));
        changer(22, ItemBuilder.of(Material.DIODE).name("§7Temps entre deux §aswitchs")
                        .lore("§7Intervalle : §a" + Text.duration(settings.getInterval())),
                delta -> setTime(SwitchSettings.INTERVAL, settings.getInterval() + delta * MINUTE));
        // Il doit rester au moins un ancien dans chaque équipe.
        int max = Math.max(1, plugin.getSettings().getTeamSize() - 1);
        changer(24, ItemBuilder.of(Material.SKULL_ITEM, 3).amount(settings.getPlayers())
                        .name("§7Joueurs §aéchangés").lore("§7Par équipe : §a" + settings.getPlayers()),
                delta -> plugin.getSettings().change(SwitchSettings.PLAYERS, delta, 1, max));
        changer(29, ItemBuilder.of(Material.BARRIER).name("§7Arrêt des §aswitchs")
                .lore(settings.getEnd() == 0 ? "§7Jamais" : "§7Au bout de : §a" + Text.duration(settings.getEnd())),
                this::changeEnd);
        toggle(31, ItemBuilder.of(Material.ENDER_PEARL).name("§7Téléportation chez la nouvelle §aéquipe")
                .lore(Text.state(settings.teleports())), SwitchSettings.TELEPORT);
        toggle(33, ItemBuilder.of(Material.CHEST).name("§7Échange des §ainventaires")
                .lore(Text.state(settings.swapsInventories())), SwitchSettings.INVENTORIES);
        String problem = settings.getProblem();
        if (problem != null) {
            item(49, ItemBuilder.of(Material.BARRIER).name("§cLancement impossible").lore("§7" + problem).build());
        }
    }

    private boolean setTime(String path, int seconds) {
        if (seconds < MINUTE) {
            return false;
        }
        plugin.getSettings().setSeconds(path, seconds);
        return true;
    }

    /** Un arrêt avant le premier switch n'a pas de sens : on passe directement de "jamais" à celui-ci. */
    private boolean changeEnd(int delta) {
        int end = settings.getEnd();
        if (end == 0 && delta < 0) {
            return false;
        }
        int next = end == 0 ? settings.getFirst() : end + delta * END_STEP;
        plugin.getSettings().setSeconds(SwitchSettings.END, next < settings.getFirst() ? 0 : next);
        return true;
    }

    private void toggle(int slot, ItemBuilder item, String path) {
        button(slot, item, player -> {
            if (plugin.getTeams().canEdit(player)) {
                plugin.getSettings().toggle(path);
            }
        });
    }

    /** L'action reçoit 1 ou -1, et renvoie false si la limite est atteinte. */
    private void changer(int slot, ItemBuilder item, IntPredicate action) {
        button(slot, item, (player, rightClick) -> {
            if (plugin.getTeams().canEdit(player) && !action.test(rightClick ? -1 : 1)) {
                refuse(player);
            }
        });
    }
}
