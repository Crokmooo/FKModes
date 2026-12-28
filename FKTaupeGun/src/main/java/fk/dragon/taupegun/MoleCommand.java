package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.commands.UhcCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Base des commandes réservées aux taupes en vie. */
abstract class MoleCommand extends UhcCommand {

    protected final TaupeGunMode mode;

    MoleCommand(Main uhc, TaupeGunMode mode) {
        super(uhc);
        this.mode = mode;
    }

    protected abstract void run(Player mole, String[] args);

    @Override
    protected final void run(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        boolean allowed = plugin.getGame().isRunning() && plugin.getModes().getActive() == mode
                && plugin.getGame().isAlive(player) && !plugin.getGame().isDying(player)
                && mode.getMoles().isMole(player.getUniqueId());
        if (allowed) {
            run(player, args);
        } else {
            reply(player, "§cVous n'êtes pas une taupe.");
        }
    }
}
