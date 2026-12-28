package fk.dragon.slavemarket;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Règles des enchères : une vente à la fois, sans rien connaître du serveur. */
class Auction {

    enum BidResult {
        ACCEPTED,
        NO_SALE,
        ALREADY_LEADING,
        TEAM_FULL,
        TOO_LOW,
        TOO_EXPENSIVE
    }

    private final List<Buyer> buyers;
    private final int maxSize;
    private final int duration;
    private final int extension;

    private UUID player;
    private Buyer leader;
    private int price;
    private int remaining;

    /** @param maxSize taille maximum d'une équipe, 0 = sans limite */
    Auction(List<Buyer> buyers, int maxSize, int duration, int extension) {
        this.buyers = Collections.unmodifiableList(buyers);
        this.maxSize = maxSize;
        this.duration = duration;
        this.extension = extension;
    }

    List<Buyer> getBuyers() {
        return buyers;
    }

    /** L'acheteur correspondant à ce joueur, ou null. */
    Buyer getBuyer(UUID id) {
        return buyers.stream().filter(buyer -> buyer.getId().equals(id)).findFirst().orElse(null);
    }

    /** Joueur en vente, ou null entre deux ventes. */
    UUID getPlayer() {
        return player;
    }

    Buyer getLeader() {
        return leader;
    }

    int getPrice() {
        return price;
    }

    int getRemaining() {
        return remaining;
    }

    void open(UUID player) {
        this.player = player;
        leader = null;
        price = 0;
        remaining = duration;
    }

    /** Abandonne la vente en cours : personne ne paie. */
    void abort() {
        player = null;
        leader = null;
        price = 0;
    }

    BidResult bid(Buyer buyer, int amount) {
        if (player == null) {
            return BidResult.NO_SALE;
        }
        if (buyer == leader) {
            return BidResult.ALREADY_LEADING;
        }
        if (isFull(buyer)) {
            return BidResult.TEAM_FULL;
        }
        if (amount <= price) {
            return BidResult.TOO_LOW;
        }
        if (amount > buyer.getBudget()) {
            return BidResult.TOO_EXPENSIVE;
        }
        leader = buyer;
        price = amount;
        remaining = Math.max(remaining, extension);
        return BidResult.ACCEPTED;
    }

    /** Une seconde passe. Renvoie true quand la vente en cours est terminée. */
    boolean tick() {
        return player != null && --remaining <= 0;
    }

    /** Conclut la vente et renvoie l'équipe du joueur : le meilleur acheteur, ou la moins remplie sans enchère. */
    Buyer close() {
        Buyer winner = leader == null ? getSmallest() : leader;
        winner.buy(price);
        abort();
        return winner;
    }

    /** Équipe qui reçoit un joueur gratuit. Si toutes sont pleines, la limite est ignorée. */
    private Buyer getSmallest() {
        return buyers.stream().min(Comparator.comparingInt(Buyer::getSize)).orElseThrow(IllegalStateException::new);
    }

    /** Faux quand plus personne ne peut enchérir : inutile alors d'attendre le chrono. */
    boolean canAnyoneBid() {
        return buyers.stream().anyMatch(buyer -> buyer.getBudget() > 0 && !isFull(buyer));
    }

    private boolean isFull(Buyer buyer) {
        return maxSize > 0 && buyer.getSize() >= maxSize;
    }
}
