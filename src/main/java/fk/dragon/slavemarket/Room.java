package fk.dragon.slavemarket;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** Salle des enchères : celle de l'admin si tous ses emplacements sont réglés, sinon une salle construite ici. */
class Room {

    private static final int CENTER_X = 500;
    private static final int FLOOR = 150;
    private static final int HEIGHT = 8;
    private static final int BUYER_SPACING = 4;
    private static final int MIN_HALF_WIDTH = 8;
    private static final int BACK = -8;
    private static final int FRONT = 13;
    private static final int STAGE_Z = -4;
    private static final int BUYERS_Z = 2;
    private static final int AUDIENCE_Z = 7;
    private static final int AUDIENCE_ROWS = 3;

    private final World world;
    private final int buyers;
    private final int halfWidth;
    private final Places custom;
    /** Blocs posés par le plugin, les seuls qu'il retire ensuite. */
    private final List<Block> blocks = new ArrayList<>();

    private Room(World world, int buyers, Places custom) {
        this.world = world;
        this.buyers = buyers;
        this.halfWidth = Math.max(MIN_HALF_WIDTH, buyers * BUYER_SPACING / 2 + 2);
        this.custom = custom;
    }

    /** @param colors couleur de laine de chaque acheteur */
    static Room open(World world, Places places, List<Integer> colors) {
        boolean ready = places.isReadyFor(colors.size());
        Room room = new Room(world, colors.size(), ready ? places : null);
        if (!ready) {
            room.build(colors);
        }
        return room;
    }

    Location getStage() {
        return custom != null ? custom.get(Places.STAGE) : at(0, 2, STAGE_Z, 0);
    }

    Location getBuyer(int index) {
        return custom != null ? custom.get(Places.buyerKey(index + 1)) : at(getBuyerX(index), 2, BUYERS_Z, 180);
    }

    /** Place d'un joueur acheté : derrière son acheteur, ou au même endroit sur une map personnelle. */
    Location getTeam(int index) {
        return custom != null ? getBuyer(index) : at(getBuyerX(index), 1, BUYERS_Z + 2, 180);
    }

    Location getAudience() {
        return custom != null ? custom.get(Places.AUDIENCE) : at(0, 2, AUDIENCE_Z, 180);
    }

    private int getBuyerX(int index) {
        return index * BUYER_SPACING - (buyers - 1) * BUYER_SPACING / 2;
    }

    private Location at(int x, int y, int z, float yaw) {
        return new Location(world, CENTER_X + x + 0.5, FLOOR + y, z + 0.5, yaw, 0);
    }

    private void build(List<Integer> colors) {
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = BACK; z <= FRONT; z++) {
                place(x, 0, z, Material.SMOOTH_BRICK, 0);
                place(x, HEIGHT, z, Material.BARRIER, 0);
                if (Math.abs(x) == halfWidth || z == BACK || z == FRONT) {
                    for (int y = 1; y < HEIGHT; y++) {
                        place(x, y, z, Material.BARRIER, 0);
                    }
                }
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                place(x, 1, STAGE_Z + z, x == 0 && z == 0 ? Material.GLOWSTONE : Material.QUARTZ_BLOCK, 0);
            }
        }
        for (int i = 0; i < buyers; i++) {
            place(getBuyerX(i), 1, BUYERS_Z, Material.WOOL, colors.get(i));
        }
        // Gradins : chaque rangée est un bloc plus haute que la précédente.
        for (int row = 0; row < AUDIENCE_ROWS; row++) {
            for (int x = 1 - halfWidth; x < halfWidth; x++) {
                for (int depth = 0; depth < 2; depth++) {
                    for (int y = 1; y <= row + 1; y++) {
                        place(x, y, AUDIENCE_Z + row * 2 + depth, Material.WOOD, 0);
                    }
                }
            }
        }
    }

    /** Ne remplace jamais un bloc existant : la salle pourrait tomber sur une construction du serveur. */
    @SuppressWarnings("deprecation")
    private void place(int x, int y, int z, Material material, int data) {
        Block block = world.getBlockAt(CENTER_X + x, FLOOR + y, z);
        if (block.getType() == Material.AIR) {
            block.setTypeIdAndData(material.getId(), (byte) data, false);
            blocks.add(block);
        }
    }

    void remove() {
        blocks.forEach(block -> block.setType(Material.AIR));
        blocks.clear();
    }
}
