package fk.dragon.slavemarket;

import fk.dragon.slavemarket.Auction.BidResult;
import org.junit.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class AuctionTest {

    private final Buyer red = new Buyer(0, UUID.randomUUID(), "Red", 20);
    private final Buyer blue = new Buyer(1, UUID.randomUUID(), "Blue", 10);

    private Auction auction(int maxSize) {
        return new Auction(Arrays.asList(red, blue), maxSize, 20, 5);
    }

    @Test
    public void bestBidWinsAndPays() {
        Auction auction = auction(0);
        assertEquals(BidResult.NO_SALE, auction.bid(red, 1));
        auction.open(UUID.randomUUID());
        assertEquals(BidResult.TOO_LOW, auction.bid(red, 0));
        assertEquals(BidResult.ACCEPTED, auction.bid(red, 5));
        assertEquals(BidResult.ALREADY_LEADING, auction.bid(red, 6));
        assertEquals(BidResult.TOO_LOW, auction.bid(blue, 5));
        assertEquals(BidResult.TOO_EXPENSIVE, auction.bid(blue, 11));
        assertEquals(BidResult.ACCEPTED, auction.bid(blue, 10));
        assertSame(blue, auction.close());
        assertEquals(0, blue.getBudget());
        assertEquals(20, red.getBudget());
        assertNull(auction.getPlayer());
    }

    @Test
    public void lateBidExtendsTheSale() {
        Auction auction = auction(0);
        auction.open(UUID.randomUUID());
        for (int i = 0; i < 18; i++) {
            assertFalse(auction.tick());
        }
        assertEquals(2, auction.getRemaining());
        auction.bid(red, 1);
        assertEquals(5, auction.getRemaining());
        for (int i = 0; i < 4; i++) {
            assertFalse(auction.tick());
        }
        assertTrue(auction.tick());
    }

    @Test
    public void unsoldPlayerJoinsTheSmallestTeamForFree() {
        Auction auction = auction(0);
        auction.open(UUID.randomUUID());
        auction.bid(red, 3);
        auction.close();
        auction.open(UUID.randomUUID());
        assertSame(blue, auction.close());
        assertEquals(10, blue.getBudget());
        assertEquals(2, blue.getSize());
    }

    @Test
    public void fullOrBrokeBuyersCannotBid() {
        Auction auction = auction(2);
        auction.open(UUID.randomUUID());
        auction.bid(red, 1);
        auction.close();
        auction.open(UUID.randomUUID());
        assertEquals(BidResult.TEAM_FULL, auction.bid(red, 1));
        assertTrue(auction.canAnyoneBid());
        auction.bid(blue, 10);
        auction.close();
        assertFalse(auction.canAnyoneBid());
    }

    @Test
    public void abortedSaleCostsNothing() {
        Auction auction = auction(0);
        auction.open(UUID.randomUUID());
        auction.bid(red, 7);
        auction.abort();
        assertEquals(20, red.getBudget());
        assertEquals(1, red.getSize());
    }
}
