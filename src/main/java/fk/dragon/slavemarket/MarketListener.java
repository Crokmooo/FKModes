package fk.dragon.slavemarket;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Objets d'enchère et retour des joueurs déconnectés. */
class MarketListener implements Listener {

    /** Un même clic peut arriver deux fois : on ignore le second. */
    private static final int CLICK_COOLDOWN_TICKS = 3;

    private final Main plugin;
    private final SlaveMarketMode mode;
    private final Set<UUID> cooldown = new HashSet<>();

    MarketListener(Main plugin, SlaveMarketMode mode) {
        this.plugin = plugin;
        this.mode = mode;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        int step = getStep(event.getItem());
        if (step == 0 || event.getAction() == Action.PHYSICAL) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        MarketSession session = mode.getSession();
        UUID id = player.getUniqueId();
        if (session != null && session.isSelling() && cooldown.add(id)) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> cooldown.remove(id), CLICK_COOLDOWN_TICKS);
            session.bid(player, session.getAuction().getPrice() + step);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (getStep(event.getItemDrop().getItemStack()) != 0) {
            event.setCancelled(true);
        }
    }

    /** Montant ajouté par cet objet, ou 0 si ce n'est pas un objet d'enchère. */
    private static int getStep(ItemStack item) {
        if (item != null) {
            for (int step : MarketSession.getBidSteps()) {
                if (MarketSession.bidItem(step).isSimilar(item)) {
                    return step;
                }
            }
        }
        return 0;
    }

    /** Après FKUHC, qui envoie d'abord le joueur au lobby. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        MarketSession session = mode.getSession();
        if (session != null && session.isSelling()) {
            session.place(event.getPlayer());
        }
    }
}
