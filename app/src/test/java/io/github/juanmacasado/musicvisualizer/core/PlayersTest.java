// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.juanmacasado.musicvisualizer.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.Test;

public final class PlayersTest {
    @Test
    public void anEmptyListMeansEveryPlayer() {
        assertTrue(Players.parse("").all());
        assertTrue(Players.ALL.allows("any.player"));
        assertEquals("", Players.ALL.format());
    }

    @Test
    public void onlyChosenPlayersAreAllowed() {
        Players players = Players.of(List.of("b.two", "a.one"));
        assertTrue(players.allows("a.one"));
        assertFalse(players.allows("a.one.more"));
        assertFalse(players.allows(""));
        assertEquals("a.one,b.two", players.format());
        assertEquals(players, Players.parse(players.format()));
    }

    @Test
    public void namesThatAreNotPackagesAreIgnored() {
        assertEquals(Set.of("a.b"), Players.parse("a.b,, nope ,x y.z,.c.").packages());
    }
}
