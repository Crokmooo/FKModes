package fk.dragon.switchuhc;

import fk.dragon.uhc.config.Settings;

/** Réglages du mode, enregistrés avec ceux de FKUHC. */
class SwitchSettings {

    static final String ROOT = "modes.switch";
    static final String FIRST = ROOT + ".premier";
    static final String INTERVAL = ROOT + ".intervalle";
    static final String END = ROOT + ".fin";
    static final String PLAYERS = ROOT + ".joueurs_par_equipe";
    static final String TELEPORT = ROOT + ".teleportation";
    static final String INVENTORIES = ROOT + ".inventaires";

    static final int NEVER = -1;
    private static final int MIN_TEAM_SIZE = 2;

    private final Settings settings;

    SwitchSettings(Settings settings) {
        this.settings = settings;
    }

    int getFirst() {
        return settings.getSeconds(FIRST);
    }

    int getInterval() {
        return settings.getSeconds(INTERVAL);
    }

    /** Temps de jeu après lequel il n'y a plus de switch, 0 = sans fin. */
    int getEnd() {
        return settings.getSeconds(END);
    }

    int getPlayers() {
        return settings.getInt(PLAYERS);
    }

    boolean teleports() {
        return settings.isOn(TELEPORT);
    }

    boolean swapsInventories() {
        return settings.isOn(INVENTORIES);
    }

    /** Secondes avant le prochain switch, 0 si c'est maintenant, ou NEVER s'il n'y en a plus. */
    int getRemaining(int now) {
        int next = getFirst();
        if (now > next) {
            int interval = Math.max(1, getInterval());
            // Arrondi au switch suivant.
            next += (now - next + interval - 1) / interval * interval;
        }
        return getEnd() > 0 && next > getEnd() ? NEVER : next - now;
    }

    /** Raison qui rend ces réglages injouables, ou null. */
    String getProblem() {
        int teamSize = settings.getTeamSize();
        if (teamSize < MIN_TEAM_SIZE) {
            return "Le Switch se joue au minimum en To" + MIN_TEAM_SIZE + ".";
        }
        if (getPlayers() >= teamSize) {
            return "Il y a trop de joueurs échangés pour jouer en To" + teamSize + ".";
        }
        if (getEnd() > 0 && getEnd() < getFirst()) {
            return "Les switchs s'arrêtent avant le premier.";
        }
        return null;
    }
}
