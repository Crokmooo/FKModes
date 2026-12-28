package fk.dragon.slavemarket;

import java.util.UUID;

/** Acheteur et son équipe. S'il est remplacé, l'équipe garde son budget et ses joueurs. */
class Buyer {

    private final int index;
    private UUID id;
    private String name;
    private int budget;
    /** Taille de l'équipe, acheteur compris. */
    private int size = 1;

    Buyer(int index, UUID id, String name, int budget) {
        this.index = index;
        this.id = id;
        this.name = name;
        this.budget = budget;
    }

    /** Position dans la liste des équipes, à partir de 0. */
    int getIndex() {
        return index;
    }

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }

    void replaceBy(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    int getBudget() {
        return budget;
    }

    int getSize() {
        return size;
    }

    void buy(int price) {
        budget -= price;
        size++;
    }
}
