package za.co.neroland.nerolandcore.wood;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

/** Living wood: the names the loaders call by, and the tags other mods build on. */
class LivingWoodTest {

    /** Forge and NeoForge reach these by name and parameters only, so a rename would fail silently. */
    @Test
    void everyBlockAnswersTheLoadersFireQuestions() throws NoSuchMethodException {
        for (Class<?> type : List.of(LivingWoodBlock.class, LivingWoodStairBlock.class, LivingWoodSlabBlock.class)) {
            for (String method : List.of("getFlammability", "getFireSpreadSpeed", "getBurnOdds", "getIgniteOdds")) {
                assertEquals(int.class, type.getDeclaredMethod(method, BlockState.class, BlockGetter.class,
                        BlockPos.class, Direction.class).getReturnType(), type.getSimpleName() + "." + method);
            }
        }
    }

    @Test
    void tagsHoldTheBlocksAndLeaveTheLogsToOtherMods() throws IOException {
        for (String kind : List.of(kind("block"), kind("item"))) {
            assertEquals(3, values("neroland/tags/" + kind + "/living_wood.json").size());
            assertEquals("nerolandcore:living_planks", values("minecraft/tags/" + kind + "/planks.json").get(0).getAsString());
        }
        assertTrue(values("neroland/tags/" + kind("item") + "/living_logs.json").isEmpty());
    }

    /** Tag folders were plural before Minecraft 1.21. */
    private static String kind(String name) {
        return LivingWoodTest.class.getResource("/data/neroland/tags/" + name + "/living_wood.json") != null
                ? name : name + "s";
    }

    private static JsonArray values(String path) throws IOException {
        try (InputStream in = LivingWoodTest.class.getResourceAsStream("/data/" + path)) {
            assertNotNull(in, path);
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return json.getAsJsonArray("values");
        }
    }
}
