package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** /reveal : une super-taupe se révèle d'abord comme taupe, puis comme super-taupe si elle recommence. */
class RevealCommand extends MoleCommand {

    RevealCommand(Main uhc, TaupeGunMode mode) {
        super(uhc, mode);
    }

    @Override
    protected void run(Player mole, String[] args) {
        Moles moles = mode.getMoles();
        if (moles.reveal(mole.getUniqueId())) {
            announce(mole, "§cune taupe");
        } else if (moles.revealSuper(mole.getUniqueId())) {
            announce(mole, "§4une super-taupe");
        } else {
            reply(mole, "§cVous vous êtes déjà révélé.");
        }
    }

    private void announce(Player mole, String role) {
        Bukkit.broadcastMessage(Main.PREFIX + plugin.getTeams().format(mole) + " §7se révèle être " + role + " §7!");
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), Sound.GHAST_SCREAM, 1, 1);
        }
    }
}
