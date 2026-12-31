package za.co.neroland.nerolandcore.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class PlanCodeTest {

    private static Plan room() {
        Plan.Builder builder = new Plan.Builder();
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 4; z++) {
                builder.add(x + 3, 2, z + 7, "minecraft:stone");
            }
        }
        builder.add(3, 3, 7, "minecraft:oak_door[facing=west,hinge=right]").add(7, 5, 10, "nerodecor:rug[color=red]");
        Plan plan = builder.build(2, PlanLimits.ROOM).plan();
        assertNotNull(plan);
        return plan.withName(" My \u00a7croom\n").withExtra(Map.of("purpose", "house", "level", "2"));
    }

    @Test
    void aPlanIsCutToWhatIsInIt() {
        Plan plan = room();
        assertEquals(List.of(5, 4, 4), List.of(plan.sizeX(), plan.sizeY(), plan.sizeZ()));
        assertEquals(22, plan.cells().size());
        assertEquals("My croom", plan.name());
        assertEquals(new Plan.Cell(0, 1, 0, 1), plan.cells().get(20));
    }

    @Test
    void aCodeGivesTheSamePlanBack() {
        Plan plan = room();
        String code = PlanCode.encode(plan);
        assertTrue(code.startsWith("NP1-"));
        assertEquals(plan, PlanCode.decode(code, PlanLimits.ROOM).plan());
        assertEquals(plan, PlanCode.decode("  " + code.substring(0, 20) + "\n" + code.substring(20), PlanLimits.ROOM)
                .plan());
        assertEquals(plan, PlanCode.unpack(PlanCode.pack(plan), PlanLimits.LARGEST).plan());
    }

    @Test
    void randomPlansComeBackWhole() {
        Random random = new Random(7);
        for (int round = 0; round < 40; round++) {
            Plan.Builder builder = new Plan.Builder();
            for (int i = 0; i < 1 + random.nextInt(900); i++) {
                builder.add(random.nextInt(32), random.nextInt(16), random.nextInt(32), "a:b" + random.nextInt(9));
            }
            Plan plan = builder.build(round, PlanLimits.ROOM).plan();
            assertEquals(plan, PlanCode.unpack(PlanCode.pack(plan), PlanLimits.ROOM).plan());
        }
    }

    @Test
    void theLargestPlanFitsAFile() {
        Random random = new Random(3);
        Plan.Builder builder = new Plan.Builder();
        for (int i = 0; i < 48 * 48 * 48; i++) {
            builder.add(i % 48, i / 2304, i / 48 % 48, "mod:block_" + random.nextInt(Plan.MAX_KINDS));
        }
        Plan plan = builder.build(0, PlanLimits.LARGEST).plan();
        assertNull(PlanCode.encode(plan));
        assertEquals(plan, PlanCode.unpack(PlanCode.pack(plan), PlanLimits.LARGEST).plan());
        assertEquals(PlanProblem.TOO_LARGE, PlanCode.unpack(PlanCode.pack(plan), PlanLimits.ROOM).problem());
    }

    @Test
    void whatIsWrongIsNamed() {
        String code = PlanCode.encode(room());
        assertEquals(PlanProblem.NOT_A_CODE, PlanCode.decode("hello", PlanLimits.ROOM).problem());
        assertEquals(PlanProblem.NOT_A_CODE, PlanCode.decode(null, PlanLimits.ROOM).problem());
        assertEquals(PlanProblem.DAMAGED,
                PlanCode.decode(code.substring(0, code.length() - 9), PlanLimits.ROOM).problem());
        assertEquals(PlanProblem.DAMAGED, PlanCode.decode("NP1-!!", PlanLimits.ROOM).problem());
        assertEquals(PlanProblem.TOO_LARGE, PlanCode.decode(code, new PlanLimits(4, 4, 99)).problem());
        assertEquals(PlanProblem.TOO_MANY_BLOCKS, PlanCode.decode(code, new PlanLimits(9, 9, 21)).problem());
        assertEquals(PlanProblem.EMPTY, new Plan.Builder().build(0, PlanLimits.ROOM).problem());
    }

    @Test
    void noBytesEverCrashIt() {
        byte[] good = PlanCode.pack(room());
        Random random = new Random(11);
        for (int i = 0; i < 4000; i++) {
            byte[] bad = good.clone();
            for (int hits = 0; hits <= random.nextInt(4); hits++) {
                bad[random.nextInt(bad.length)] = (byte) random.nextInt();
            }
            PlanResult result = PlanCode.decode(
                    PlanCode.PREFIX + Base64.getUrlEncoder().encodeToString(bad), PlanLimits.ROOM);
            assertTrue(result.plan() == null || result.plan().check(PlanLimits.ROOM) == null);
        }
    }

    @Test
    void everyTurnKeepsEveryBlockInside() {
        Plan plan = room();
        for (int turns = -1; turns < 5; turns++) {
            Placement placement = Placement.at(plan, 100, 64, -20, turns);
            Set<List<Integer>> places = new HashSet<>();
            for (Plan.Cell cell : plan.cells()) {
                int x = placement.worldX(cell.x(), cell.z());
                int y = placement.worldY(cell.y());
                int z = placement.worldZ(cell.x(), cell.z());
                assertTrue(placement.contains(x, y, z));
                places.add(List.of(x, y, z));
            }
            assertEquals(plan.cells().size(), places.size());
        }
    }

    @Test
    void aRoomAheadBeginsAtTheBlockAndLooksBack() {
        Plan plan = room();
        for (int towards = 0; towards < 4; towards++) {
            Placement placement = Placement.ahead(plan, 10, 5, 10, towards, 0);
            assertEquals((towards + 2) & 3, placement.front(plan));
            assertTrue(placement.contains(10, 5, 10));
            int stepX = towards == 1 ? -1 : towards == 3 ? 1 : 0;
            int stepZ = towards == 0 ? 1 : towards == 2 ? -1 : 0;
            assertTrue(!placement.contains(10 - stepX, 5, 10 - stepZ));
        }
    }

    @Test
    void aModNamesItsOwnLooks() {
        assertTrue(!PlanProperties.kept("plantest", "colour"));
        PlanProperties.keep("plantest", "colour");
        PlanProperties.keep("plantest", "look");
        assertTrue(PlanProperties.kept("plantest", "colour") && PlanProperties.own("plantest", "look"));
        assertTrue(!PlanProperties.kept("other", "colour") && !PlanProperties.kept("plantest", "waterlogged"));
    }

    @Test
    void everyProblemHasASentence() throws Exception {
        String lang;
        try (var in = PlanCodeTest.class.getResourceAsStream("/assets/nerolandcore/lang/en_us.json")) {
            lang = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        List<String> without = new ArrayList<>();
        for (PlanProblem problem : PlanProblem.values()) {
            if (!lang.contains('"' + problem.langKey() + '"')) {
                without.add(problem.langKey());
            }
        }
        assertEquals(List.of(), without);
    }
}
