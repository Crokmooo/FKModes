package fk.dragon.taupegun;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MoleDrawTest {

    private static List<UUID> players(int count) {
        List<UUID> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(UUID.randomUUID());
        }
        return players;
    }

    @Test
    public void eachTeamGetsItsMolesButKeepsALoyalPlayer() {
        List<UUID> full = players(4);
        List<UUID> pair = players(2);
        List<UUID> alone = players(1);
        Set<UUID> online = new HashSet<>(full);
        online.addAll(pair);
        online.addAll(alone);
        for (int seed = 0; seed < 200; seed++) {
            List<UUID> moles = new MoleDraw(new Random(seed)).perTeam(
                    Arrays.asList(full, pair, alone, Collections.emptyList()), online, 2);
            assertEquals(2, moles.stream().filter(full::contains).count());
            assertEquals(1, moles.stream().filter(pair::contains).count());
            assertEquals(3, moles.size());
        }
    }

    @Test
    public void disconnectedPlayersAreNeverChosen() {
        List<UUID> team = players(3);
        Set<UUID> online = new HashSet<>(team.subList(0, 1));
        for (int seed = 0; seed < 50; seed++) {
            assertEquals(team.subList(0, 1), new MoleDraw(new Random(seed)).among(team, online, 2));
        }
    }

    @Test
    public void everyoneCanBeChosen() {
        List<UUID> team = players(3);
        Set<UUID> seen = new HashSet<>();
        for (int seed = 0; seed < 200; seed++) {
            seen.addAll(new MoleDraw(new Random(seed)).among(team, new HashSet<>(team), 1));
        }
        assertEquals(3, seen.size());
    }

    @Test
    public void groups() {
        MoleDraw draw = new MoleDraw(new Random(1));
        List<UUID> moles = players(5);
        assertEquals(1, draw.group(moles, 0).size());
        List<List<UUID>> pairs = draw.group(moles, 2);
        assertEquals(3, pairs.size());
        assertEquals(1, pairs.get(2).size());
        Set<UUID> all = new HashSet<>();
        pairs.forEach(all::addAll);
        assertEquals(new HashSet<>(moles), all);
        assertTrue(draw.group(Collections.emptyList(), 0).isEmpty());
    }

    @Test
    public void superMolesLeaveTheirAlliesButKeepTheChat() {
        List<UUID> group = players(3);
        Moles moles = new Moles();
        moles.setGroups(Collections.singletonList(group));
        UUID traitor = group.get(0);
        assertFalse(moles.revealSuper(traitor));
        moles.addSupers(Collections.singletonList(traitor));
        assertEquals(group, moles.getGroup(traitor));
        assertEquals(group.subList(1, 3), moles.getAllies(group.get(1)));
        assertTrue(moles.reveal(traitor));
        assertFalse(moles.reveal(traitor));
        assertTrue(moles.revealSuper(traitor));
        assertFalse(moles.revealSuper(traitor));
    }
}
