package fk.dragon.slavemarket;

import fk.dragon.uhc.config.Settings;

/** Réglages du mode, enregistrés avec ceux de FKUHC. */
class MarketSettings {

    static final String ROOT = "modes.slavemarket";
    static final String RANDOM_BUYERS = ROOT + ".acheteurs_hasard";
    static final String BUYER_COUNT = ROOT + ".nombre_acheteurs";
    static final String BUDGET = ROOT + ".budget";
    static final String DURATION = ROOT + ".duree";
    static final String EXTENSION = ROOT + ".rallonge";
    static final String MAX_SIZE = ROOT + ".taille_max";
    static final String KEEP_DIAMONDS = ROOT + ".garder_diamants";

    static final int MIN_BUYERS = 2;

    private final Settings settings;

    MarketSettings(Settings settings) {
        this.settings = settings;
    }

    boolean hasRandomBuyers() {
        return settings.isOn(RANDOM_BUYERS);
    }

    int getBuyerCount() {
        return settings.getInt(BUYER_COUNT);
    }

    int getBudget() {
        return settings.getInt(BUDGET);
    }

    int getDuration() {
        return settings.getInt(DURATION);
    }

    int getExtension() {
        return settings.getInt(EXTENSION);
    }

    /** 0 = sans limite. */
    int getMaxSize() {
        return settings.getInt(MAX_SIZE);
    }

    boolean keepsDiamonds() {
        return settings.isOn(KEEP_DIAMONDS);
    }

    /** Raison qui empêche les enchères, ou null. */
    String getProblem(int chosenBuyers, int participants) {
        int buyers = hasRandomBuyers() ? getBuyerCount() : chosenBuyers;
        if (buyers < MIN_BUYERS) {
            return "Il faut choisir au moins " + MIN_BUYERS + " acheteurs connectés.";
        }
        if (participants <= buyers) {
            return "Il faut au moins un joueur à vendre, en plus des " + buyers + " acheteurs.";
        }
        if (getMaxSize() > 0 && getMaxSize() * buyers < participants) {
            return "Les équipes sont trop petites pour accueillir les " + participants + " joueurs.";
        }
        return null;
    }
}
