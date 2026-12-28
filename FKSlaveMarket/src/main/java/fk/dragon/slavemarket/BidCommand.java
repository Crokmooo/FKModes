package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.commands.UhcCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /bid : propose un prix total. */
class BidCommand extends UhcCommand {

    private final SlaveMarketMode mode;

    BidCommand(Main uhc, SlaveMarketMode mode) {
        super(uhc);
        this.mode = mode;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        if (mode.getSession() == null || !mode.getSession().isSelling()) {
            reply(player, "§cIl n'y a pas d'enchères en ce moment.");
        } else if (args.length != 1 || !args[0].matches("\\d{1,6}")) {
            reply(player, "§cErreur: /bid <montant>");
        } else {
            mode.getSession().bid(player, Integer.parseInt(args[0]));
        }
    }
}
