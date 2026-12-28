package fk.dragon.switchuhc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/** Tirage des échanges, sans rien connaître du serveur. */
class SwitchDraw {

    private final Random random;

    SwitchDraw(Random random) {
        this.random = random;
    }

    /**
     * Associe chaque joueur tiré à celui d'une autre équipe dont il prend la place.
     * Le résultat est vide s'il n'y a pas au moins deux équipes avec un joueur disponible.
     */
    <T> Map<T, T> draw(Collection<List<T>> teams, int perTeam) {
        List<List<T>> shuffled = teams.stream().map(ArrayList::new).collect(Collectors.toList());
        shuffled.forEach(team -> Collections.shuffle(team, random));
        Map<T, T> places = new LinkedHashMap<>();
        // À chaque tour, un joueur par équipe : ils tournent en cercle, donc personne ne reste chez lui.
        for (int round = 0; round < perTeam; round++) {
            int index = round;
            List<T> circle = shuffled.stream()
                    .filter(team -> team.size() > index).map(team -> team.get(index)).collect(Collectors.toList());
            if (circle.size() < 2) {
                break;
            }
            Collections.shuffle(circle, random);
            for (int i = 0; i < circle.size(); i++) {
                places.put(circle.get(i), circle.get((i + 1) % circle.size()));
            }
        }
        return places;
    }
}
