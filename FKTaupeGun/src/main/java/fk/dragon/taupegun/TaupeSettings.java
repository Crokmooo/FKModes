package fk.dragon.taupegun;

import fk.dragon.uhc.config.Settings;

/** Réglages du mode, enregistrés avec ceux de FKUHC. */
class TaupeSettings {

    static final String ROOT = "modes.taupegun";
    static final String PER_TEAM = ROOT + ".par_equipe";
    static final String MOLES_PER_TEAM = ROOT + ".taupes_par_equipe";
    static final String MOLES_TOTAL = ROOT + ".taupes_total";
    static final String GROUP_SIZE = ROOT + ".taille_groupe";
    static final String DRAW_TIME = ROOT + ".tirage";
    static final String SUPER = ROOT + ".super.actif";
    static final String SUPER_COUNT = ROOT + ".super.nombre";
    static final String SUPER_DRAW_TIME = ROOT + ".super.tirage";

    static final int MIN_TEAM_SIZE = 3;

    private final Settings settings;

    TaupeSettings(Settings settings) {
        this.settings = settings;
    }

    boolean isPerTeam() {
        return settings.isOn(PER_TEAM);
    }

    /** Réglage du nombre de taupes : par équipe et au total sont retenus séparément. */
    String getMolesPath() {
        return isPerTeam() ? MOLES_PER_TEAM : MOLES_TOTAL;
    }

    int getMoles() {
        return settings.getInt(getMolesPath());
    }

    int getGroupSize() {
        return settings.getInt(GROUP_SIZE);
    }

    int getDrawTime() {
        return settings.getSeconds(DRAW_TIME);
    }

    boolean hasSuperMoles() {
        return settings.isOn(SUPER);
    }

    int getSuperMoles() {
        return settings.getInt(SUPER_COUNT);
    }

    int getSuperDrawTime() {
        return settings.getSeconds(SUPER_DRAW_TIME);
    }

    /** Raison qui rend ces réglages injouables, ou null. */
    String getProblem() {
        int teamSize = settings.getTeamSize();
        if (teamSize < MIN_TEAM_SIZE) {
            return "Le Taupe Gun se joue au minimum en To" + MIN_TEAM_SIZE + ".";
        }
        if (isPerTeam() && getMoles() >= teamSize) {
            return "Il y a trop de taupes par équipe pour jouer en To" + teamSize + ".";
        }
        if (hasSuperMoles() && getSuperDrawTime() <= getDrawTime()) {
            return "Les super-taupes doivent être désignées après les taupes.";
        }
        return null;
    }
}
