package fk.dragon.slavemarket;

import fk.dragon.uhc.Main;
import fk.dragon.uhc.menu.Menu;
import fk.dragon.uhc.menu.ModeMenu;
import fk.dragon.uhc.util.ItemBuilder;
import fk.dragon.uhc.util.Text;
import org.bukkit.Material;

import java.util.Collections;

/** Réglages du Slave Market. Clic gauche pour augmenter, clic droit pour diminuer. */
class MarketMenu extends Menu {

    private static final int MAX_BUYERS = 16;
    private static final int BUDGET_STEP = 8;
    private static final int MAX_BUDGET = 640;
    private static final int DURATION_STEP = 5;
    private static final int MAX_DURATION = 120;
    private static final int MAX_EXTENSION = 30;
    private static final int MAX_TEAM_SIZE = 50;

    private final SlaveMarketMode mode;
    private final MarketSettings settings;

    MarketMenu(Main uhc, SlaveMarketMode mode, MarketSettings settings) {
        super(uhc, "§6Config > §bSlave Market", 54);
        this.mode = mode;
        this.settings = settings;
    }

    @Override
    protected void render() {
        glass(3, BORDER);
        backButton(BACK_SLOT, new ModeMenu(plugin));
        button(RESET_SLOT, ItemBuilder.of(Material.EMPTY_MAP).name("§7Remettre les paramètres par §4défaut"),
                player -> {
                    if (plugin.getTeams().canEdit(player)) {
                        plugin.getSettings().reset(Collections.singleton(MarketSettings.ROOT));
                    }
                });
        renderBuyers();
        changer(23, ItemBuilder.of(Material.DIAMOND).name("§7Budget des §bacheteurs")
                        .lore("§7Diamants : §b" + settings.getBudget()),
                MarketSettings.BUDGET, BUDGET_STEP, BUDGET_STEP, MAX_BUDGET);
        int maxSize = settings.getMaxSize();
        // Une limite de 1 empêcherait tout achat : on passe directement de "sans limite" à 2.
        button(25, ItemBuilder.of(Material.BANNER, 6).name("§7Taille maximum d'une §3équipe")
                .lore(maxSize == 0 ? "§7Sans limite" : "§7Acheteur compris : §3" + maxSize), (player, rightClick) -> {
                    int step = maxSize == 0 || maxSize == 2 && rightClick ? 2 : 1;
                    if (plugin.getTeams().canEdit(player) && !plugin.getSettings().change(
                            MarketSettings.MAX_SIZE, rightClick ? -step : step, 0, MAX_TEAM_SIZE)) {
                        refuse(player);
                    }
                });
        changer(29, ItemBuilder.of(Material.WATCH).name("§7Durée d'une §evente")
                        .lore("§7Secondes : §e" + settings.getDuration()),
                MarketSettings.DURATION, DURATION_STEP, DURATION_STEP, MAX_DURATION);
        changer(31, ItemBuilder.of(Material.FEATHER).name("§7Rallonge après une §eenchère")
                        .lore("§7Il reste au moins : §e" + settings.getExtension() + "s"),
                MarketSettings.EXTENSION, 1, 0, MAX_EXTENSION);
        toggle(33, ItemBuilder.of(Material.DIAMOND_BLOCK).name("§7Garder les §bdiamants§7 restants en jeu")
                .lore(Text.state(settings.keepsDiamonds())).glow(settings.keepsDiamonds()),
                MarketSettings.KEEP_DIAMONDS);
        renderStatus();
    }

    private void renderBuyers() {
        boolean random = settings.hasRandomBuyers();
        toggle(19, ItemBuilder.of(random ? Material.EYE_OF_ENDER : Material.NAME_TAG).name("§7Choix des §bacheteurs")
                .lore(random ? "§6Tirés au sort" : "§aChoisis par l'host"), MarketSettings.RANDOM_BUYERS);
        if (random) {
            changer(21, ItemBuilder.of(Material.SKULL_ITEM, 3).name("§7Nombre d'§bacheteurs")
                            .lore("§7Actuel §8:§b " + settings.getBuyerCount()).amount(settings.getBuyerCount()),
                    MarketSettings.BUYER_COUNT, 1, MarketSettings.MIN_BUYERS, MAX_BUYERS);
        } else {
            button(21, ItemBuilder.of(Material.SKULL_ITEM, 3).name("§7Choisir les §bacheteurs")
                            .lore("§7Actuel §8:§b " + mode.getChosenBuyers().size()),
                    player -> new BuyersMenu(plugin, mode, this).open(player));
        }
    }

    private void renderStatus() {
        MarketSession session = mode.getSession();
        String problem = mode.getLaunchProblem();
        if (session != null && session.isReady()) {
            button(49, ItemBuilder.of(Material.ANVIL).name("§7Refaire les §benchères")
                    .lore("§7Les équipes sont déjà formées.", "§7Clique pour tout recommencer."), player -> {
                        if (plugin.getTeams().canEdit(player)) {
                            mode.stop(true);
                            plugin.getTeams().generate();
                        }
                    });
        } else if (session == null && problem != null) {
            item(49, ItemBuilder.of(Material.BARRIER).name("§cLancement impossible").lore("§7" + problem).build());
        }
    }

    private void toggle(int slot, ItemBuilder item, String path) {
        button(slot, item, player -> {
            if (plugin.getTeams().canEdit(player)) {
                plugin.getSettings().toggle(path);
            }
        });
    }

    private void changer(int slot, ItemBuilder item, String path, int step, int min, int max) {
        button(slot, item, (player, rightClick) -> {
            if (plugin.getTeams().canEdit(player)
                    && !plugin.getSettings().change(path, rightClick ? -step : step, min, max)) {
                refuse(player);
            }
        });
    }
}
