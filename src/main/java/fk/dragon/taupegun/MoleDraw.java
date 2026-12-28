package fk.dragon.taupegun;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Tirages au sort du mode. */
class MoleDraw {

    private final Random random;

    MoleDraw(Random random) {
        this.random = random;
    }

    /** Tire count taupes dans chaque équipe de joueurs en vie. */
    List<UUID> perTeam(Collection<List<UUID>> teams, Set<UUID> online, int count) {
        List<UUID> moles = new ArrayList<>();
        for (List<UUID> team : teams) {
            moles.addAll(among(team, online, count));
        }
        return moles;
    }

    /** Tire count taupes parmi les joueurs connectés, en laissant toujours au moins un joueur en vie qui n'en est pas une. */
    List<UUID> among(Collection<UUID> alive, Set<UUID> online, int count) {
        List<UUID> candidates = alive.stream().filter(online::contains).collect(Collectors.toList());
        return pick(candidates, Math.min(count, alive.size() - 1));
    }

    List<UUID> pick(Collection<UUID> candidates, int count) {
        List<UUID> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled, random);
        return new ArrayList<>(shuffled.subList(0, Math.max(0, Math.min(count, shuffled.size()))));
    }

    /** Répartit les taupes au hasard en groupes de size joueurs. 0 les met toutes ensemble. */
    List<List<UUID>> group(Collection<UUID> moles, int size) {
        List<UUID> shuffled = pick(moles, moles.size());
        int step = size <= 0 ? Math.max(1, shuffled.size()) : size;
        List<List<UUID>> groups = new ArrayList<>();
        for (int i = 0; i < shuffled.size(); i += step) {
            groups.add(new ArrayList<>(shuffled.subList(i, Math.min(shuffled.size(), i + step))));
        }
        return groups;
    }
}
