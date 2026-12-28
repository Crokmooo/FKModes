package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/** /t : message aux taupes en vie du même groupe. */
class MoleChatCommand extends MoleCommand {

    MoleChatCommand(Main uhc, TaupeGunMode mode) {
        super(uhc, mode);
    }

    @Override
    protected void run(Player mole, String[] args) {
        if (args.length == 0) {
            reply(mole, "§cErreur: /t <message>");
            return;
        }
        String message = "§7[§cTaupes§7] §c" + mole.getName() + " §7» " + String.join(" ", args);
        for (UUID id : mode.getMoles().getGroup(mole.getUniqueId())) {
            Player member = Bukkit.getPlayer(id);
            if (member != null && plugin.getGame().isAlive(member)) {
                member.sendMessage(message);
            }
        }
    }
}
