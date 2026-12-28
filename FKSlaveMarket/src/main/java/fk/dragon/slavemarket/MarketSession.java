package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.game.Game.Launch;
import fk.dragon.uhc.team.UhcTeam;
import fk.dragon.uhc.util.ItemBuilder;
import fk.dragon.uhc.util.Text;
import fk.dragon.uhc.util.Titles;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Déroulement des enchères, de l'ouverture de la salle jusqu'au départ de la partie. */
class MarketSession {

    private static final int DELAY_BETWEEN_SALES = 3;
    private static final int FIRST_BID_SLOT = 6;
    private static final int[] BID_STEPS = {1, 5, 10};

    private final Main uhc;
    private final MarketSettings settings;
    private final Auction auction;
    /** Équipes dans l'ordre des acheteurs. */
    private final List<UhcTeam> teams;
    private final Room room;
    private final Set<UUID> queue = new LinkedHashSet<>();
    private int delay = DELAY_BETWEEN_SALES;
    private boolean paused;
    private boolean finished;
    private boolean closed;

    MarketSession(Main uhc, MarketSettings settings, Places places, List<Player> buyers) {
        this.uhc = uhc;
        this.settings = settings;
        this.teams = uhc.getTeams().create(buyers.size());
        List<Buyer> list = new ArrayList<>();
        for (Player player : buyers) {
            list.add(new Buyer(list.size(), player.getUniqueId(), player.getName(), settings.getBudget()));
            uhc.getTeams().join(player, teams.get(list.size() - 1));
        }
        this.auction = new Auction(list, settings.getMaxSize(), settings.getDuration(), settings.getExtension());
        this.room = Room.open(uhc.getLobby().getWorld(), places,
                teams.stream().map(UhcTeam::getColor).collect(Collectors.toList()));
        broadcast("§7Les §benchères§7 commencent ! Chaque acheteur a " + diamonds(settings.getBudget()) + "§7.");
        buyers.forEach(this::place);
        enqueueNewcomers();
    }

    static List<Player> getParticipants() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(player -> player.getGameMode() == GameMode.ADVENTURE).collect(Collectors.toList());
    }

    static ItemStack bidItem(int step) {
        return ItemBuilder.of(Material.DIAMOND).name("§b+" + step).lore("§7Clique pour enchérir").amount(step).build();
    }

    static int[] getBidSteps() {
        return BID_STEPS.clone();
    }

    Auction getAuction() {
        return auction;
    }

    /** Vrai si les ventes sont finies et que personne n'a refait les équipes depuis. */
    boolean isReady() {
        return finished && !closed && uhc.getTeams().getTeams().containsAll(teams);
    }

    boolean isSelling() {
        return !finished && !closed;
    }

    boolean isClosed() {
        return closed;
    }

    /** Appelé chaque seconde. */
    void tick() {
        Launch launch = uhc.getGame().getLaunch();
        if (closed || launch == Launch.STARTED) {
            return;
        }
        if (finished) {
            if (!isReady()) {
                close(true);
            }
            return;
        }
        if (launch != Launch.PREPARING) {
            // L'host a annulé, ou un admin a remis la partie en attente.
            close(true);
            uhc.getTeams().generate();
            return;
        }
        enqueueNewcomers();
        if (!isEveryBuyerOnline()) {
            return;
        }
        if (auction.getPlayer() == null) {
            if (--delay <= 0) {
                openNextSale();
            }
        } else if (getSellable(auction.getPlayer()) == null) {
            broadcast("§7La vente est annulée : le joueur n'est plus là.");
            auction.abort();
            delay = DELAY_BETWEEN_SALES;
        } else if (auction.tick()) {
            concludeSale();
            delay = DELAY_BETWEEN_SALES;
        }
        uhc.getSidebar().refresh();
    }

    /** Ajoute à la file les joueurs sans équipe : les arrivants, et ceux qui reviennent. */
    private void enqueueNewcomers() {
        List<Player> newcomers = getParticipants().stream()
                .filter(player -> uhc.getTeams().getTeam(player) == null)
                .filter(player -> !queue.contains(player.getUniqueId()))
                .filter(player -> !player.getUniqueId().equals(auction.getPlayer()))
                .collect(Collectors.toList());
        Collections.shuffle(newcomers);
        for (Player player : newcomers) {
            queue.add(player.getUniqueId());
            place(player);
        }
    }

    private boolean isEveryBuyerOnline() {
        Buyer missing = auction.getBuyers().stream()
                .filter(buyer -> Bukkit.getPlayer(buyer.getId()) == null).findFirst().orElse(null);
        if (missing != null && !paused) {
            broadcast("§cEnchères en pause : §6" + missing.getName() + "§c est déconnecté.");
            broadcast("§7L'host peut le remplacer avec §6/market remplace " + missing.getName() + " <joueur>§7.");
        } else if (missing == null && paused) {
            broadcast("§aLes enchères reprennent !");
        }
        if (paused != (missing != null)) {
            paused = missing != null;
            uhc.getSidebar().refresh();
        }
        return missing == null;
    }

    /** Le joueur s'il peut toujours être vendu, sinon null. */
    private Player getSellable(UUID id) {
        Player player = Bukkit.getPlayer(id);
        return player != null && player.getGameMode() == GameMode.ADVENTURE
                && uhc.getTeams().getTeam(player) == null ? player : null;
    }

    private Player pollQueue() {
        while (!queue.isEmpty()) {
            UUID id = queue.iterator().next();
            queue.remove(id);
            Player player = getSellable(id);
            if (player != null) {
                return player;
            }
        }
        return null;
    }

    private void openNextSale() {
        Player player = pollQueue();
        while (player != null && !auction.canAnyoneBid()) {
            // Plus personne ne peut enchérir : les derniers joueurs sont répartis sans attendre.
            auction.open(player.getUniqueId());
            concludeSale();
            player = pollQueue();
        }
        if (player == null) {
            finish();
            return;
        }
        auction.open(player.getUniqueId());
        player.teleport(room.getStage());
        broadcast("§6" + player.getName() + "§7 est en vente !");
        for (Player online : Bukkit.getOnlinePlayers()) {
            Titles.send(online, 5, 30, 5, "§6" + player.getName(), "§7est en vente !");
        }
    }

    private void concludeSale() {
        Player player = Bukkit.getPlayer(auction.getPlayer());
        int price = auction.getPrice();
        boolean bought = auction.getLeader() != null;
        Buyer winner = auction.close();
        UhcTeam team = teams.get(winner.getIndex());
        uhc.getTeams().join(player, team);
        place(player);
        String destination = team.getTextColor() + winner.getName();
        broadcast(bought
                ? "§6" + player.getName() + "§7 est vendu à " + destination + "§7 pour " + diamonds(price) + "§7 !"
                : "§6" + player.getName() + "§7 rejoint gratuitement l'équipe de " + destination + "§7.");
        playSound(Sound.LEVEL_UP);
    }

    private void finish() {
        finished = true;
        broadcast("§aLes enchères sont terminées !");
        for (UhcTeam team : teams) {
            broadcast("§8[" + team.getTextColor() + team.getId() + "§8] " + team.getTextColor()
                    + String.join("§7, " + team.getTextColor(), team.getMemberNames()));
        }
        // Rend l'inventaire normal du lobby aux acheteurs.
        auction.getBuyers().stream().map(buyer -> Bukkit.getPlayer(buyer.getId()))
                .filter(player -> player != null).forEach(uhc.getLobby()::resetInventory);
        uhc.getSidebar().refresh();
        uhc.getLauncher().finishPreparation();
    }

    /** Enchère d'un joueur, avec une réponse s'il n'a pas le droit. */
    void bid(Player player, int amount) {
        Buyer buyer = auction.getBuyer(player.getUniqueId());
        if (buyer == null) {
            reply(player, "§cVous n'êtes pas un acheteur.");
            return;
        }
        if (paused) {
            reply(player, "§cLes enchères sont en pause.");
            return;
        }
        switch (auction.bid(buyer, amount)) {
            case ACCEPTED:
                broadcast(teams.get(buyer.getIndex()).getTextColor() + buyer.getName() + "§7 propose "
                        + diamonds(amount) + "§7.");
                playSound(Sound.ORB_PICKUP);
                uhc.getSidebar().refresh();
                break;
            case NO_SALE:
                reply(player, "§cAucun joueur n'est en vente.");
                break;
            case ALREADY_LEADING:
                reply(player, "§cVous avez déjà la meilleure offre.");
                break;
            case TEAM_FULL:
                reply(player, "§cVotre équipe est complète.");
                break;
            case TOO_LOW:
                reply(player, "§cIl faut proposer plus de " + auction.getPrice() + ".");
                break;
            default:
                reply(player, "§cIl ne vous reste que " + diamonds(buyer.getBudget()) + "§c.");
        }
    }

    /** Met un autre joueur à la place d'un acheteur. Renvoie la raison d'un refus, ou null. */
    String replace(String buyerName, Player substitute) {
        Buyer buyer = auction.getBuyers().stream()
                .filter(other -> other.getName().equalsIgnoreCase(buyerName)).findFirst().orElse(null);
        if (buyer == null) {
            return buyerName + " n'est pas un acheteur.";
        }
        if (getSellable(substitute.getUniqueId()) == null || substitute.getUniqueId().equals(auction.getPlayer())) {
            return "Le remplaçant doit être un joueur en attente, pas encore vendu.";
        }
        Player previous = Bukkit.getPlayer(buyer.getId());
        queue.remove(substitute.getUniqueId());
        uhc.getTeams().remove(buyer.getId());
        buyer.replaceBy(substitute.getUniqueId(), substitute.getName());
        uhc.getTeams().join(substitute, teams.get(buyer.getIndex()));
        place(substitute);
        broadcast("§6" + substitute.getName() + "§7 devient acheteur à la place de §6" + buyerName + "§7.");
        if (previous != null) {
            uhc.getLobby().resetInventory(previous);
        }
        return null;
    }

    /** Téléporte un joueur à sa place dans la salle et lui donne ses objets. */
    void place(Player player) {
        Buyer buyer = auction.getBuyer(player.getUniqueId());
        UhcTeam team = uhc.getTeams().getTeam(player);
        if (buyer != null) {
            player.teleport(room.getBuyer(buyer.getIndex()));
            for (int i = 0; i < BID_STEPS.length && !finished; i++) {
                player.getInventory().setItem(FIRST_BID_SLOT + i, bidItem(BID_STEPS[i]));
            }
        } else if (team != null && teams.contains(team)) {
            player.teleport(room.getTeam(teams.indexOf(team)));
        } else {
            player.teleport(room.getAudience());
        }
    }

    List<String> getLines(UUID viewer) {
        List<String> lines = new ArrayList<>();
        lines.add(paused ? "§cEn pause" : "§7Mode : §bSlave Market");
        lines.add(" ");
        if (auction.getPlayer() == null) {
            lines.add("§7Prochaine vente...");
        } else {
            Player player = Bukkit.getPlayer(auction.getPlayer());
            Buyer leader = auction.getLeader();
            lines.add("§7Vente : §6" + (player == null ? "?" : player.getName()));
            lines.add("§7Prix : §b" + auction.getPrice());
            lines.add("§7Par : " + (leader == null ? "§8personne"
                    : teams.get(leader.getIndex()).getTextColor() + leader.getName()));
            lines.add("§7Temps : §e" + auction.getRemaining() + "s");
        }
        lines.add(" ");
        lines.add("§7Encore à vendre : §d" + queue.size());
        Buyer buyer = auction.getBuyer(viewer);
        if (buyer != null) {
            lines.add("§7Budget : §b" + buyer.getBudget());
        }
        return lines;
    }

    /** Donne aux acheteurs ce qu'ils n'ont pas dépensé. */
    void giveRemainingDiamonds() {
        for (Buyer buyer : auction.getBuyers()) {
            Player player = Bukkit.getPlayer(buyer.getId());
            if (player != null && uhc.getGame().isAlive(player) && buyer.getBudget() > 0) {
                player.getInventory().addItem(new ItemStack(Material.DIAMOND, buyer.getBudget())).values()
                        .forEach(left -> player.getWorld().dropItem(player.getLocation(), left));
            }
        }
    }

    void close(boolean backToLobby) {
        if (closed) {
            return;
        }
        closed = true;
        if (backToLobby) {
            getParticipants().forEach(uhc.getLobby()::sendToLobby);
        }
        room.remove();
        uhc.getSidebar().refresh();
    }

    private static void playSound(Sound sound) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), sound, 1, 1);
        }
    }

    private static String diamonds(int count) {
        return "§b" + count + " " + Text.plural(count, "diamant");
    }

    private static void broadcast(String message) {
        Bukkit.broadcastMessage(Main.PREFIX + message);
    }

    private static void reply(Player player, String message) {
        player.sendMessage(Main.PREFIX + message);
    }
}
