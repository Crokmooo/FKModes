package fk.dragon.switchuhc;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

/** Invincibilité des joueurs qui viennent d'être téléportés, perdue s'ils attaquent. */
class SwitchListener implements Listener {

    private final SwitchMode mode;

    SwitchListener(SwitchMode mode) {
        this.mode = mode;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && mode.isProtected((Player) event.getEntity())) {
            event.setCancelled(true);
        }
    }

    /** Seulement si le coup porte vraiment, et sur un autre joueur. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        Object source = event.getDamager() instanceof Projectile
                ? ((Projectile) event.getDamager()).getShooter() : event.getDamager();
        if (source instanceof Player && event.getEntity() instanceof Player && !source.equals(event.getEntity())) {
            mode.removeProtection((Player) source);
        }
    }
}
