package za.co.neroland.nerolandcore.veinmine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;

class VeinScanTest {

    @Test
    void packingMatchesBlockPos() {
        int[][] points = { { 0, 0, 0 }, { 12, -64, -7 }, { -29_999_999, 319, 29_999_999 }, { 5, -2048 + 1, 3 } };
        for (int[] p : points) {
            assertEquals(new BlockPos(p[0], p[1], p[2]).asLong(), VeinScan.pack(p[0], p[1], p[2]));
            long packed = VeinScan.pack(p[0], p[1], p[2]);
            assertEquals(p[0], VeinScan.x(packed));
            assertEquals(p[1], VeinScan.y(packed));
            assertEquals(p[2], VeinScan.z(packed));
        }
    }

    @Test
    void findsTouchingBlocksIncludingDiagonalsNearestFirst() {
        Set<Long> ore = new HashSet<>();
        ore.add(VeinScan.pack(0, 0, 0));
        ore.add(VeinScan.pack(1, 0, 0));
        ore.add(VeinScan.pack(2, 1, 1)); // diagonal to (1,0,0)
        ore.add(VeinScan.pack(5, 0, 0)); // not connected
        List<Long> found = VeinScan.scan(VeinScan.pack(0, 0, 0), 10, ore::contains);
        assertEquals(List.of(VeinScan.pack(1, 0, 0), VeinScan.pack(2, 1, 1)), found);
        assertFalse(found.contains(VeinScan.pack(0, 0, 0)), "the origin is not part of the list");
    }

    @Test
    void stopsAtTheLimit() {
        List<Long> found = VeinScan.scan(VeinScan.pack(0, 64, 0), 7, packed -> true);
        assertEquals(7, found.size());
        assertTrue(VeinScan.scan(VeinScan.pack(0, 64, 0), 0, packed -> true).isEmpty());
    }

    @Test
    void neverVisitsMoreThanTheBudget() {
        int[] calls = { 0 };
        VeinScan.scan(VeinScan.pack(0, 64, 0), 1_000_000, packed -> {
            calls[0]++;
            return true;
        });
        assertTrue(calls[0] < VeinScan.MAX_VISITED + 27);
    }
}
