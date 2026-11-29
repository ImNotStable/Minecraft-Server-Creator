package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import org.junit.jupiter.api.Test;

class TourStopsTest {
    /** A roofed 7x7 stone hut on a stone floor at y 0, door in its south wall at 3,1,6, open ground around to z 14. */
    private static BlockGrid hut() {
        Region r = Region.of("world", -4, 0, -4, 10, 9, 14);
        int[] b = new int[Math.toIntExact(r.volume())];
        for (int z = -4; z <= 14; z++) {
            for (int x = -4; x <= 10; x++) {
                b[r.index(x, 0, z)] = 1;
                for (int y = 1; y <= 5; y++) {
                    boolean inHut = x >= 0 && x <= 6 && z >= 0 && z <= 6;
                    boolean shell = y == 5 || x == 0 || x == 6 || z == 0 || z == 6;
                    b[r.index(x, y, z)] = inHut && shell ? 1 : 0;
                }
            }
        }
        b[r.index(3, 1, 6)] = 2;
        b[r.index(3, 2, 6)] = 3;
        return new BlockGrid(r, List.of("minecraft:air", "minecraft:stone",
                "minecraft:oak_door[facing=south,half=lower,hinge=left,open=false]",
                "minecraft:oak_door[facing=south,half=upper,hinge=left,open=false]"), b);
    }

    @Test
    void stopsAtAnIssueThenOutsideAndInsideTheDoorThenAround() {
        List<TourStops.Stop> stops = TourStops.plan(hut(),
                List.of(Review.Fix.of("dark rooms: 100% of the floor inside has no light"),
                        Review.Fix.of("half doors: 1 (first at -2,1,12) lack")), 6);
        assertThat(stops).extracting(TourStops.Stop::label).containsExactly("half doors at -2,1,12",
                "door at 3,1,6, from outside", "inside the door at 3,1,6", "the build from the north",
                "the build from the east", "the build from the south");
        TourStops.Stop outside = stops.get(1);
        assertThat(outside.ez()).isEqualTo(10.5); // south of the door, under the sky
        assertThat(outside.ey()).isEqualTo(1 + TourStops.EYE);
        assertThat(stops.get(2).ez()).isEqualTo(5.0); // a step inside
    }

    /** A 64x64 grass town: a 12x10 plank house with a south door, an 8x8 one to the south-east with a north door. */
    private static BlockGrid town() {
        return town(false);
    }

    /** {@link #town()}, with a shed 10 blocks south of the big house where its street view would first stand. */
    private static BlockGrid town(boolean shed) {
        Region r = Region.of("world", 0, 0, 0, 63, 9, 63);
        int[] b = new int[Math.toIntExact(r.volume())];
        for (int z = 0; z <= 63; z++) {
            for (int x = 0; x <= 63; x++) {
                b[r.index(x, 0, z)] = 1;
            }
        }
        house(r, b, 10, 10, 21, 19);
        house(r, b, 40, 40, 47, 47);
        if (shed) {
            house(r, b, 12, 30, 20, 37);
        }
        b[r.index(15, 1, 19)] = 3;
        b[r.index(15, 2, 19)] = 0;
        b[r.index(44, 1, 40)] = 4;
        b[r.index(44, 2, 40)] = 0;
        return new BlockGrid(r, List.of("minecraft:air", "minecraft:grass_block", "minecraft:oak_planks",
                "minecraft:oak_door[facing=south,half=lower,hinge=left,open=false]",
                "minecraft:oak_door[facing=north,half=lower,hinge=left,open=false]"), b);
    }

    private static void house(Region r, int[] b, int x0, int z0, int x1, int z1) {
        for (int y = 1; y <= 6; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    boolean shell = y == 6 || x == x0 || x == x1 || z == z0 || z == z1;
                    b[r.index(x, y, z)] = shell ? 2 : 0;
                }
            }
        }
    }

    @Test
    void aTownIsSeenFromItsStreetsLargestBuildingFirstThenInsideItsDoors() {
        List<TourStops.Stop> stops = TourStops.plan(town(), List.of(), 6);
        assertThat(stops.get(0).label()).endsWith("from the south"); // the big house, from the side facing the middle
        assertThat(stops.get(0).ez()).isGreaterThan(20).isLessThan(40);
        assertThat(stops.get(0).ey()).isEqualTo(1 + TourStops.EYE);
        assertThat(stops.get(1).label()).endsWith("from the north");
        assertThat(stops.subList(2, 4)).extracting(TourStops.Stop::label)
                .containsExactly("inside the door at 15,1,19", "inside the door at 44,1,40");
        assertThat(stops).extracting(TourStops.Stop::label).noneMatch(l -> l.contains("from outside"));
    }

    @Test
    void insideADoorUnderAPorchRoofIsStillTheRoom() {
        BlockGrid g = hut();
        Region r = g.region();
        int[] b = g.blocks().clone();
        for (int z = 7; z <= 9; z++) {
            for (int x = 1; x <= 5; x++) {
                b[r.index(x, 5, z)] = 1; // a porch roof over the door's outside
            }
        }
        List<TourStops.Stop> stops = TourStops.plan(new BlockGrid(r, g.palette(), b), List.of(), 6);
        assertThat(stops).filteredOn(s -> s.label().startsWith("inside the door")).singleElement()
                .satisfies(s -> assertThat(s.ez()).isEqualTo(5.0));
    }

    @Test
    void aStreetViewStandsOnTheGroundNotOnANeighboursRoof() {
        TourStops.Stop first = TourStops.plan(town(true), List.of(), 6).get(0);
        assertThat(first.label()).endsWith("from the south");
        assertThat(first.ey()).isEqualTo(1 + TourStops.EYE);
        assertThat(first.ez()).isLessThan(29);
    }
}
