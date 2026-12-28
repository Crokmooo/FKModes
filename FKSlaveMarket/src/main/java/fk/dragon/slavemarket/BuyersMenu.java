package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;

/** Choix des acheteurs parmi les joueurs connectés. */
class BuyersMenu extends Menu {

    private static final int MAX_PLAYERS = 45;

    private final SlaveMarketMode mode;
    private final Menu previous;

    BuyersMenu(Main uhc, SlaveMarketMode mode, Menu previous) {
        super(uhc, "§bSlave Market §6> Acheteurs", 54);
        this.mode = mode;
        this.previous = previous;
    }

    @Override
    protected void render() {
        backButton(BACK_SLOT, previous);
        Set<UUID> buyers = mode.getChosenBuyers();
        int slot = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (slot >= MAX_PLAYERS) {
                break;
            }
            UUID id = online.getUniqueId();
            boolean chosen = buyers.contains(id);
            button(slot++, ItemBuilder.of(Material.SKULL_ITEM, 3).name((chosen ? "§b" : "§7") + online.getName())
                    .lore(chosen ? "§aAcheteur" : "§7Clique pour en faire un acheteur").glow(chosen), player -> {
                        if (plugin.getTeams().canEdit(player) && !buyers.remove(id)) {
                            buyers.add(id);
                        }
                    });
        }
    }
}
