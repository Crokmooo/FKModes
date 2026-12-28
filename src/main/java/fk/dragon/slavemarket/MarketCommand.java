package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.commands.UhcCommand;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

/** /market : remplacement d'un acheteur et emplacements de la salle. */
class MarketCommand extends UhcCommand {

    private final SlaveMarketMode mode;

    MarketCommand(Main uhc, SlaveMarketMode mode) {
        super(uhc);
        this.mode = mode;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        boolean host = sender instanceof Player && plugin.getHosts().isHost((Player) sender);
        if (is(args, 0, "remplace") && (sender.isOp() || host)) {
            replace(sender, args);
        } else if (!sender.isOp()) {
            reply(sender, "§cVous n'avez pas la permission de faire ça.");
        } else if (is(args, 0, "set")) {
            set(sender, args);
        } else if (is(args, 0, "info")) {
            info(sender);
        } else if (is(args, 0, "reset")) {
            mode.getPlaces().reset();
            reply(sender, "§7Les emplacements ont été oubliés : la salle automatique sera utilisée.");
        } else {
            reply(sender, "§cErreur: /market <remplace,set,info,reset>");
        }
    }

    private void replace(CommandSender sender, String[] args) {
        Player substitute = args.length == 3 ? Bukkit.getPlayerExact(args[2]) : null;
        if (mode.getSession() == null || !mode.getSession().isSelling()) {
            reply(sender, "§cIl n'y a pas d'enchères en ce moment.");
        } else if (args.length != 3) {
            reply(sender, "§cErreur: /market remplace <acheteur> <joueur>");
        } else if (substitute == null) {
            reply(sender, "§c" + args[2] + " n'est pas connecté.");
        } else {
            String problem = mode.getSession().replace(args[1], substitute);
            if (problem != null) {
                reply(sender, "§c" + problem);
            }
        }
    }

    private void set(CommandSender sender, String[] args) {
        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }
        String key;
        if (args.length == 2 && is(args, 1, Places.STAGE, Places.AUDIENCE)) {
            key = args[1].toLowerCase();
        } else if (args.length == 3 && is(args, 1, Places.BUYER) && args[2].matches("[1-9]\\d?")) {
            key = Places.buyerKey(Integer.parseInt(args[2]));
        } else {
            reply(sender, "§cErreur: /market set <vente|public|acheteur <numéro>>");
            return;
        }
        if (mode.getPlaces().set(key, player.getLocation())) {
            reply(sender, "§7L'emplacement §b" + key.replace('.', ' ') + "§7 a été enregistré.");
        } else {
            reply(sender, "§cErreur: Ce monde est supprimé après chaque partie, choisissez celui du lobby.");
        }
    }

    private void info(CommandSender sender) {
        Places places = mode.getPlaces();
        reply(sender, "§7Vente : " + state(places.get(Places.STAGE) != null)
                + "§7, public : " + state(places.get(Places.AUDIENCE) != null)
                + "§7, acheteurs : §b" + places.countBuyers());
    }

    private static String state(boolean set) {
        return set ? "§aréglé" : "§cmanquant";
    }

    @Override
    protected Collection<String> complete(String[] args) {
        if (args.length == 1) {
            return Arrays.asList("remplace", "set", "info", "reset");
        }
        if (args.length == 2 && is(args, 0, "set")) {
            return Arrays.asList(Places.STAGE, Places.AUDIENCE, Places.BUYER);
        }
        if (is(args, 0, "remplace") && args.length <= 3) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        }
        return super.complete(args);
    }
}
