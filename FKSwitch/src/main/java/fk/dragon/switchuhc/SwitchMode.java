package fk.dragon.switchuhc;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.mode.UhcMode;
import fk.dragon.uhc.team.UhcTeam;
import fk.dragon.uhc.util.Text;
import fk.dragon.uhc.util.Titles;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

/** À intervalles réguliers, des joueurs tirés au sort changent d'équipe. */
public class SwitchMode extends UhcMode {

    private static final int PROTECTION_SECONDS = 10;
    private static final List<Integer> ANNOUNCED = Arrays.asList(60, 30, 10, 5, 4, 3, 2, 1);

    /** Ce qu'un joueur laisse à celui qui prend sa place, relevé avant que quiconque ne bouge. */
    private static class Place {
        private final UhcTeam team;
        private final Location location;
        private final ItemStack[] contents;
        private final ItemStack[] armor;

        private Place(Player player, UhcTeam team) {
            this.team = team;
            this.location = player.getLocation();
            this.contents = copy(player.getInventory().getContents());
            this.armor = copy(player.getInventory().getArmorContents());
        }

        private static ItemStack[] copy(ItemStack[] items) {
            return Arrays.stream(items).map(item -> item == null ? null : item.clone()).toArray(ItemStack[]::new);
        }
    }

    private final SwitchSettings settings;
    private final SwitchDraw draw = new SwitchDraw(new Random());
    /** Joueurs invincibles après une téléportation, avec le temps de jeu où cela s'arrête. */
    private final Map<UUID, Integer> protections = new HashMap<>();

    SwitchMode(Main uhc) {
        super(uhc, "switch", "Switch", Material.ENDER_PEARL,
                "§7À intervalles réguliers, des joueurs",
                "§7tirés au sort changent d'équipe.");
        this.settings = new SwitchSettings(uhc.getSettings());
    }

    @Override
    public Menu createMenu() {
        return new SwitchMenu(uhc, settings);
    }

    @Override
    public String getLaunchProblem() {
        return settings.getProblem();
    }

    @Override
    public List<String> getGameLines(UUID player) {
        int remaining = settings.getRemaining(uhc.getGame().getElapsedSeconds());
        return Collections.singletonList("§7Switch : " + (remaining == SwitchSettings.NEVER
                ? "§8terminé" : "§a" + remaining / 60 + "m " + remaining % 60 + "s"));
    }

    @Override
    public void onStart() {
        protections.clear();
    }

    @Override
    public void onEnd() {
        protections.clear();
    }

    @Override
    public void onSecond(int elapsedSeconds) {
        protections.values().removeIf(end -> end <= elapsedSeconds);
        int remaining = settings.getRemaining(elapsedSeconds);
        if (remaining == 0) {
            switchPlayers();
        } else if (ANNOUNCED.contains(remaining)) {
            Bukkit.broadcastMessage(Main.PREFIX + "§7Le §aSwitch§7 a lieu dans §a" + remaining + "§7 "
                    + Text.plural(remaining, "seconde") + ".");
        }
    }

    boolean isProtected(Player player) {
        return protections.containsKey(player.getUniqueId());
    }

    void removeProtection(Player player) {
        if (protections.remove(player.getUniqueId()) != null) {
            player.sendMessage(Main.PREFIX + "§7Vous n'êtes plus §einvincible§7.");
        }
    }

    private void switchPlayers() {
        List<List<Player>> teams = uhc.getTeams().getTeams().stream()
                .map(this::getAvailable).collect(Collectors.toList());
        Map<Player, Player> swaps = draw.draw(teams, settings.getPlayers());
        if (swaps.isEmpty()) {
            Bukkit.broadcastMessage(Main.PREFIX + "§7Pas de §aSwitch§7 : il faut au moins deux équipes disponibles.");
            return;
        }
        // Fermer l'inventaire rend au joueur les objets de sa grille de craft et de son curseur.
        swaps.keySet().forEach(Player::closeInventory);
        Map<Player, Place> places = new LinkedHashMap<>();
        Map<Player, UhcTeam> destinations = new LinkedHashMap<>();
        swaps.forEach((player, replaced) -> {
            Place place = new Place(replaced, uhc.getTeams().getTeam(replaced));
            places.put(player, place);
            destinations.put(player, place.team);
        });
        Bukkit.broadcastMessage(Main.PREFIX + "§a§lSwitch !");
        for (Map.Entry<Player, UhcTeam> entry : destinations.entrySet()) {
            Bukkit.broadcastMessage(Main.PREFIX + uhc.getTeams().format(entry.getKey())
                    + "§7 rejoint la team " + label(entry.getValue()) + "§7.");
        }
        uhc.getTeams().move(destinations);
        places.forEach(this::settle);
        places.forEach(this::tell);
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), Sound.ENDERMAN_TELEPORT, 1, 1);
        }
        uhc.getSidebar().refresh();
    }

    /** Membres vivants et connectés. Un joueur qui vient de mourir attend encore son élimination. */
    private List<Player> getAvailable(UhcTeam team) {
        return team.getMembers().stream().map(Bukkit::getPlayer).filter(Objects::nonNull)
                .filter(player -> uhc.getGame().isAlive(player) && !uhc.getGame().isDying(player) && !player.isDead())
                .collect(Collectors.toList());
    }

    private void settle(Player player, Place place) {
        if (settings.swapsInventories()) {
            player.getInventory().setContents(place.contents);
            player.getInventory().setArmorContents(place.armor);
            player.updateInventory();
        }
        if (settings.teleports()) {
            // Le serveur refuse de téléporter un joueur qui en porte un autre.
            player.eject();
            player.leaveVehicle();
            protections.put(player.getUniqueId(), uhc.getGame().getElapsedSeconds() + PROTECTION_SECONDS);
            player.setFallDistance(0);
            player.teleport(place.location);
        }
    }

    private void tell(Player player, Place place) {
        Titles.send(player, 10, 60, 10, "§aSwitch !", "§7Vous rejoignez la team " + label(place.team));
        String mates = place.team.getMembers().stream()
                .filter(member -> !member.equals(player.getUniqueId()))
                .filter(uhc.getGame().getAlivePlayers()::contains)
                .map(member -> place.team.getTextColor() + place.team.getMemberName(member))
                .collect(Collectors.joining("§7, "));
        player.sendMessage(Main.PREFIX + (mates.isEmpty()
                ? "§7Vous êtes seul en vie dans cette équipe." : "§7Vos nouveaux coéquipiers : " + mates));
        if (settings.teleports()) {
            player.sendMessage(Main.PREFIX + "§7Vous êtes §einvincible§7 pendant " + PROTECTION_SECONDS
                    + " secondes, sauf si vous attaquez.");
        }
    }

    private static String label(UhcTeam team) {
        return "§8[" + team.getTextColor() + team.getId() + "§8]";
    }
}
