package fk.dragon.taupegun;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Les taupes de la partie en cours et ce qu'elles ont déjà fait. */
class Moles {

    private final List<List<UUID>> groups = new ArrayList<>();
    private final Set<UUID> supers = new LinkedHashSet<>();
    private final Set<UUID> claimed = new HashSet<>();
    private final Set<UUID> revealed = new HashSet<>();
    private final Set<UUID> revealedSupers = new HashSet<>();

    void setGroups(List<List<UUID>> groups) {
        this.groups.clear();
        this.groups.addAll(groups);
    }

    void addSupers(List<UUID> players) {
        supers.addAll(players);
    }

    /** Numéro du groupe de cette taupe à partir de 0, ou -1 si ce n'en est pas une. */
    int getGroupIndex(UUID player) {
        for (int i = 0; i < groups.size(); i++) {
            if (groups.get(i).contains(player)) {
                return i;
            }
        }
        return -1;
    }

    int getGroupCount() {
        return groups.size();
    }

    /** Taupes qui se parlent avec /t. Les super-taupes en font toujours partie. */
    List<UUID> getGroup(UUID mole) {
        int index = getGroupIndex(mole);
        return index == -1 ? Collections.emptyList() : Collections.unmodifiableList(groups.get(index));
    }

    /** Taupes du groupe qui gagnent ensemble, donc sans les super-taupes. */
    List<UUID> getAllies(UUID mole) {
        return getGroup(mole).stream().filter(member -> !isSuper(member)).collect(Collectors.toList());
    }

    List<UUID> getAll() {
        return groups.stream().flatMap(List::stream).collect(Collectors.toList());
    }

    Set<UUID> getSupers() {
        return Collections.unmodifiableSet(supers);
    }

    boolean isMole(UUID player) {
        return getGroupIndex(player) != -1;
    }

    boolean isSuper(UUID player) {
        return supers.contains(player);
    }

    boolean hasClaimed(UUID mole) {
        return claimed.contains(mole);
    }

    void setClaimed(UUID mole) {
        claimed.add(mole);
    }

    /** Renvoie false si la taupe s'est déjà révélée. */
    boolean reveal(UUID mole) {
        return revealed.add(mole);
    }

    boolean revealSuper(UUID mole) {
        return isSuper(mole) && revealedSupers.add(mole);
    }
}
