package fk.dragon.switchuhc;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class SwitchDrawTest {

    /** La première lettre est l'équipe. */
    private static final List<List<String>> TEAMS = Arrays.asList(
            Arrays.asList("a1", "a2", "a3"), Arrays.asList("b1", "b2", "b3"),
            Collections.singletonList("c1"), Collections.<String>emptyList());

    @Test
    public void everyoneTakesAPlaceInAnotherTeam() {
        for (int seed = 0; seed < 200; seed++) {
            for (int perTeam = 1; perTeam <= 3; perTeam++) {
                Map<String, String> places = new SwitchDraw(new Random(seed)).draw(TEAMS, perTeam);
                assertEquals(1 + 2 * perTeam, places.size());
                // Chaque place libérée est reprise une seule fois : les tailles ne changent pas.
                assertEquals(places.keySet(), new HashSet<>(places.values()));
                places.forEach((player, replaced) -> assertNotEquals(player.charAt(0), replaced.charAt(0)));
            }
        }
    }

    @Test
    public void needsTwoTeams() {
        SwitchDraw draw = new SwitchDraw(new Random(1));
        assertTrue(draw.draw(Collections.singletonList(Arrays.asList("a1", "a2")), 1).isEmpty());
        assertTrue(draw.draw(Collections.<List<String>>emptyList(), 1).isEmpty());
    }
}
