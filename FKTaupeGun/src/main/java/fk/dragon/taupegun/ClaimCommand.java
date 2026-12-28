package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import org.bukkit.entity.Player;

/** /claim : un kit au hasard, une seule fois par partie. */
class ClaimCommand extends MoleCommand {

    ClaimCommand(Main uhc, TaupeGunMode mode) {
        super(uhc, mode);
    }

    @Override
    protected void run(Player mole, String[] args) {
        if (mode.getMoles().hasClaimed(mole.getUniqueId())) {
            reply(mole, "§cVous avez déjà reçu votre kit.");
            return;
        }
        String kit = mode.pickKit();
        if (kit == null) {
            reply(mole, "§cIl n'y a aucun kit de taupe dans cette partie.");
            return;
        }
        mode.getMoles().setClaimed(mole.getUniqueId());
        mode.getKits().get(kit).addTo(plugin, mole);
        reply(mole, "§7Vous avez reçu le kit §e" + kit + "§7.");
    }
}
