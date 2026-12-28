package fk.dragon.taupegun;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.mode.Camp;
import fk.dragon.uhc.mode.UhcMode;
import fk.dragon.uhc.player.KitCollection;
import fk.dragon.uhc.team.UhcTeam;
import fk.dragon.uhc.util.Titles;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Des joueurs tirés au sort trahissent leur équipe en cours de partie. */
public class TaupeGunMode extends UhcMode {

    private final TaupeSettings settings;
    private final KitCollection kits;
    private final Random random = new Random();
    private final MoleDraw draw = new MoleDraw(random);
    private Moles moles = new Moles();
    private boolean drawn;
    private boolean supersDrawn;

    TaupeGunMode(Main uhc) {
        super(uhc, "taupegun", "Taupe Gun", Material.RABBIT_HIDE,
                "§7Des taupes sont désignées en secret",
                "§7dans les équipes et doivent les trahir.",
                "§7Le §cFriendly Fire§7 est toujours activé.");
        this.settings = new TaupeSettings(uhc.getSettings());
        this.kits = new KitCollection(uhc, getId());
    }

    KitCollection getKits() {
        return kits;
    }

    Moles getMoles() {
        return moles;
    }

    @Override
    public Menu createMenu() {
        return new TaupeGunMenu(uhc, settings, kits);
    }

    @Override
    public String getLaunchProblem() {
        return settings.getProblem();
    }

    /** Sans cela, une taupe ne pourrait pas attaquer son équipe, et le refus la trahirait. */
    @Override
    public boolean isFriendlyFireForced() {
        return true;
    }

    @Override
    public void onStart() {
        moles = new Moles();
        drawn = false;
        supersDrawn = false;
    }

    @Override
    public void onSecond(int elapsedSeconds) {
        if (!drawn && elapsedSeconds >= settings.getDrawTime()) {
            drawn = true;
            drawMoles();
        }
        if (drawn && !supersDrawn && settings.hasSuperMoles() && elapsedSeconds >= settings.getSuperDrawTime()) {
            supersDrawn = true;
            drawSupers();
        }
    }

    private void drawMoles() {
        Set<UUID> alive = uhc.getGame().getAlivePlayers();
        Set<UUID> online = getOnline(alive);
        List<UUID> chosen;
        if (settings.isPerTeam()) {
            List<List<UUID>> teams = uhc.getTeams().getTeams().stream()
                    .map(UhcTeam::getMembers)
                    .map(members -> members.stream().filter(alive::contains).collect(Collectors.toList()))
                    .collect(Collectors.toList());
            chosen = draw.perTeam(teams, online, settings.getMoles());
        } else {
            chosen = draw.among(alive, online, settings.getMoles());
        }
        moles.setGroups(draw.group(chosen, settings.getGroupSize()));
        Bukkit.broadcastMessage(Main.PREFIX + "§7Les §ctaupes §7ont été désignées !");
        for (UUID mole : chosen) {
            tell(mole, "§cVous êtes une taupe !", "§7Trahissez votre équipe",
                    "§7Vous êtes une §ctaupe §7: gagnez avec les autres taupes, contre votre équipe.",
                    "§c/t <message> §7pour leur parler, §c/claim §7pour recevoir un kit,"
                            + " §c/reveal §7pour vous révéler.");
        }
    }

    /** Rien n'est annoncé : les autres taupes ne doivent pas savoir qu'il y a un traître parmi elles. */
    private void drawSupers() {
        List<UUID> alive = moles.getAll().stream()
                .filter(uhc.getGame().getAlivePlayers()::contains).collect(Collectors.toList());
        List<UUID> chosen = draw.pick(getOnline(alive), settings.getSuperMoles());
        moles.addSupers(chosen);
        for (UUID mole : chosen) {
            tell(mole, "§4Vous êtes une super-taupe !", "§7Gagnez seul",
                    "§7Vous êtes une §4super-taupe §7: vous devez maintenant gagner §4seul§7.",
                    "§7Les autres taupes ne le savent pas, et vous gardez l'accès à §c/t§7.");
        }
    }

    private static Set<UUID> getOnline(Collection<UUID> players) {
        return players.stream().filter(player -> Bukkit.getPlayer(player) != null).collect(Collectors.toSet());
    }

    private static void tell(UUID id, String title, String subtitle, String... lines) {
        Player player = Bukkit.getPlayer(id);
        Titles.send(player, 10, 60, 10, title, subtitle);
        for (String line : lines) {
            player.sendMessage(Main.PREFIX + line);
        }
    }

    @Override
    public Camp getCamp(UUID player) {
        if (moles.isSuper(player)) {
            return new Camp("super:" + player, "§e§l, la §4§lSuper-Taupe", Collections.singletonList(player),
                    Color.MAROON, Color.BLACK);
        }
        int group = moles.getGroupIndex(player);
        if (group != -1) {
            String number = moles.getGroupCount() > 1 ? " §8§l[§c§l" + (group + 1) + "§8§l]" : "";
            return new Camp("taupes:" + group, "§e§l des §c§lTaupes" + number, moles.getAllies(player),
                    Color.RED, Color.ORANGE);
        }
        return getTeamCamp(player, member -> !moles.isMole(member));
    }

    @Override
    public void onEnd() {
        announceNames("§7Taupes : §c", moles.getAll());
        announceNames("§7Super-taupes : §4", moles.getSupers());
    }

    private void announceNames(String label, Collection<UUID> players) {
        if (!players.isEmpty()) {
            Bukkit.broadcastMessage(Main.PREFIX + label + players.stream()
                    .map(uhc.getTeams()::getPlayerName).collect(Collectors.joining("§7, " + label.substring(label.length() - 2))));
        }
    }

    /** Kit au hasard, ou null s'il n'y en a aucun. */
    String pickKit() {
        List<String> names = kits.getNames();
        return names.isEmpty() ? null : names.get(random.nextInt(names.size()));
    }
}
