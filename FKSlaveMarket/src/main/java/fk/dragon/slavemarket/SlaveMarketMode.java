package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.mode.UhcMode;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Les équipes se forment aux enchères, puis la partie se joue comme en Classique. */
public class SlaveMarketMode extends UhcMode {

    private final MarketSettings settings;
    private final Places places;
    /** Acheteurs choisis par l'host pour la prochaine partie. */
    private final Set<UUID> chosenBuyers = new LinkedHashSet<>();
    private MarketSession session;

    SlaveMarketMode(Main uhc, Places places) {
        super(uhc, "slavemarket", "Slave Market", Material.DIAMOND,
                "§7Des acheteurs forment leur équipe",
                "§7aux enchères avant la partie.");
        this.settings = new MarketSettings(uhc.getSettings());
        this.places = places;
    }

    Places getPlaces() {
        return places;
    }

    /** Enchères en cours ou terminées en attente du départ, sinon null. */
    MarketSession getSession() {
        return session;
    }

    Set<UUID> getChosenBuyers() {
        return chosenBuyers;
    }

    /** Appelé chaque seconde par le plugin, même hors partie. */
    void tick() {
        if (session != null) {
            session.tick();
            if (session.isClosed()) {
                session = null;
            }
        }
    }

    void stop(boolean backToLobby) {
        if (session != null) {
            session.close(backToLobby);
            session = null;
        }
    }

    @Override
    public Menu createMenu() {
        return new MarketMenu(uhc, this, settings);
    }

    @Override
    public boolean formsTeams() {
        return true;
    }

    @Override
    public String getLaunchProblem() {
        if (session != null && session.isReady()) {
            return null;
        }
        List<Player> participants = MarketSession.getParticipants();
        return settings.getProblem(getOnlineBuyers(participants).size(), participants.size());
    }

    private List<Player> getOnlineBuyers(List<Player> participants) {
        return chosenBuyers.stream().map(Bukkit::getPlayer).filter(Objects::nonNull)
                .filter(participants::contains).collect(Collectors.toList());
    }

    /** Si le compte à rebours a été annulé après les enchères, elles ne sont pas refaites. */
    @Override
    public boolean prepare(Player host) {
        if (session != null && session.isReady()) {
            return true;
        }
        stop(false);
        List<Player> buyers = new ArrayList<>(MarketSession.getParticipants());
        if (settings.hasRandomBuyers()) {
            Collections.shuffle(buyers);
            buyers = buyers.subList(0, settings.getBuyerCount());
        } else {
            buyers = getOnlineBuyers(buyers);
        }
        if (!places.isEmpty() && !places.isReadyFor(buyers.size())) {
            host.sendMessage(Main.PREFIX + "§6Il manque des emplacements pour " + buyers.size()
                    + " acheteurs (/market info) : la salle automatique est utilisée.");
        }
        session = new MarketSession(uhc, settings, places, buyers);
        return false;
    }

    @Override
    public List<String> getWaitingLines(UUID player) {
        return session != null && session.isSelling() ? session.getLines(player) : null;
    }

    @Override
    public void onStart() {
        if (session != null && settings.keepsDiamonds()) {
            session.giveRemainingDiamonds();
        }
        stop(false);
    }
}
