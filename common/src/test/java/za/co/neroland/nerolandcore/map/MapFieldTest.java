package za.co.neroland.nerolandcore.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static za.co.neroland.nerolandcore.map.MapTestSupport.OVERWORLD;
import static za.co.neroland.nerolandcore.map.MapTestSupport.id;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.map.MapEvents.FieldMeasured;
import za.co.neroland.nerolandcore.map.MapTestSupport.FakeProvider;

/** Field declarations, the field sink, the guarded field query and the measured event (Core 1.27.0). */
class MapFieldTest {

    private static final Identifier SMOG = id("fake", "smog");
    private static final MapFieldInfo INFO = MapFieldInfo.of(SMOG, "map.field.fake.smog", 0f, 100f,
            MapFieldInfo.Ramp.TOXIC);
    private static final MapViewer VIEWER = MapTestSupport.online(UUID.randomUUID(), OVERWORLD, 0, 0);
    private static final MapBounds NEAR = MapBounds.around(0, 0, 256);

    @AfterEach
    void clear() {
        MapLayerRegistry.clearForTest();
    }

    @Test
    void fieldInfoIsValidated() {
        assertThrows(IllegalArgumentException.class,
                () -> MapFieldInfo.of(SMOG, "map.k", 5f, 5f, MapFieldInfo.Ramp.HEAT));
        assertThrows(IllegalArgumentException.class,
                () -> MapFieldInfo.of(SMOG, "map.k", Float.NaN, 5f, MapFieldInfo.Ramp.HEAT));
        assertThrows(IllegalArgumentException.class,
                () -> MapFieldInfo.of(SMOG, "map.k", 0f, Float.POSITIVE_INFINITY, MapFieldInfo.Ramp.HEAT));
        assertThrows(IllegalArgumentException.class, () -> MapFieldInfo.of(SMOG, "Bad Key", 0f, 1f,
                MapFieldInfo.Ramp.HEAT));
        assertThrows(IllegalArgumentException.class, () -> INFO.withUnit("Bad Unit"));
        assertThrows(IllegalArgumentException.class, () -> INFO.withSchema(0));
        assertThrows(IllegalArgumentException.class, () -> MapFieldInfo.of(SMOG, "map.k", 0f, 1f, null));
        assertEquals("fake", INFO.modId());
        assertTrue(INFO.withMeasuredOnly(true).measuredOnly());
    }

    @Test
    void theSinkClampsAndRefusesBadChunks() {
        MapFieldSink sink = MapFieldSink.create(INFO, NEAR);
        assertTrue(sink.chunk(0, 0, 150f));
        assertTrue(sink.chunk(1, 0, -3f));
        assertTrue(sink.chunk(2, 0, 42.5f));
        assertFalse(sink.chunk(3, 0, Float.NaN));
        assertFalse(sink.chunk(4, 0, Float.NEGATIVE_INFINITY));
        assertFalse(sink.chunk(0, 0, 1f), "a chunk is given once");
        assertFalse(sink.chunk(100, 0, 1f), "outside the bounds");
        assertTrue(sink.chunk(-16, 0, 1f), "a chunk that only touches the bounds edge counts");
        assertEquals(4, sink.rejected());
        sink.seal();
        assertFalse(sink.chunk(5, 0, 1f));
        assertFalse(sink.isFull());
        MapFieldResult r = sink.result(0);
        assertEquals(4, r.size());
        assertEquals(100f, r.value(0));
        assertEquals(0f, r.value(1));
        assertEquals(42.5f, r.value(2));
        assertEquals(1, r.chunkX(1));
        assertEquals(-16, r.chunkX(3));
        assertEquals(0, r.chunkZ(3));
        assertFalse(r.truncated());
        r.chunks()[0] = 77L;
        assertEquals(0, r.chunkX(0), "the result's arrays are copies");
    }

    @Test
    void theSinkCapsAtFourThousandChunksAndMarksTruncated() {
        MapFieldSink sink = MapFieldSink.create(INFO, new MapBounds(-8192, -8192, 8191, 8191));
        int accepted = 0;
        for (int x = 0; x < 80 && !sink.isFull(); x++) {
            for (int z = 0; z < 80; z++) {
                if (sink.chunk(x, z, 1f)) {
                    accepted++;
                }
            }
        }
        assertEquals(MapFieldSink.MAX_CHUNKS_PER_QUERY, accepted);
        assertTrue(sink.isFull());
        assertFalse(sink.chunk(500, 500, 1f));
        assertTrue(sink.result(0).truncated());
    }

    @Test
    void registrationValidatesFieldsAndQueryFieldIsGuarded() {
        FakeProvider foreign = new FakeProvider("fake", List.of(), (v, d, b, s) -> { });
        foreign.fieldInfos.add(MapFieldInfo.of(id("other", "x"), "map.k", 0f, 1f, MapFieldInfo.Ramp.HEAT));
        assertThrows(IllegalArgumentException.class, () -> MapLayerRegistry.register(foreign));
        FakeProvider twice = new FakeProvider("fake", List.of(), (v, d, b, s) -> { });
        twice.fieldInfos.add(INFO);
        twice.fieldInfos.add(INFO);
        assertThrows(IllegalArgumentException.class, () -> MapLayerRegistry.register(twice));
        FakeProvider many = new FakeProvider("fake", List.of(), (v, d, b, s) -> { });
        for (int i = 0; i <= MapLayerRegistry.MAX_FIELDS_PER_PROVIDER; i++) {
            many.fieldInfos.add(MapFieldInfo.of(id("fake", "f" + i), "map.k", 0f, 1f, MapFieldInfo.Ramp.HEAT));
        }
        assertThrows(IllegalArgumentException.class, () -> MapLayerRegistry.register(many));

        AtomicReference<MapFieldSink> kept = new AtomicReference<>();
        FakeProvider p = new FakeProvider("fake", List.of(), (v, d, b, s) -> { });
        p.fieldInfos.add(INFO);
        p.fieldFn = (v, f, d, b, s) -> {
            kept.set(s);
            s.chunk(0, 0, 10f);
        };
        MapLayerRegistry.register(p);
        p.fieldInfos.add(MapFieldInfo.of(id("fake", "late"), "map.k", 0f, 1f, MapFieldInfo.Ramp.HEAT));
        assertEquals(List.of(INFO), MapLayerRegistry.fields(), "fields() is read once, at registration");
        assertEquals(INFO, MapLayerRegistry.field(SMOG).orElseThrow());
        assertTrue(MapLayerRegistry.field(id("fake", "late")).isEmpty());

        MapFieldResult r = MapLayerRegistry.queryField("fake", VIEWER, SMOG, OVERWORLD, NEAR);
        assertEquals(1, r.size());
        assertFalse(r.failed());
        assertFalse(kept.get().chunk(1, 0, 1f), "a kept sink cannot write late");

        assertSame(MapFieldResult.empty(), MapLayerRegistry.queryField("fake", VIEWER, id("fake", "late"),
                OVERWORLD, NEAR));
        assertSame(MapFieldResult.empty(), MapLayerRegistry.queryField("nobody", VIEWER, SMOG, OVERWORLD, NEAR));
        assertSame(MapFieldResult.empty(), MapLayerRegistry.queryField("fake", null, SMOG, OVERWORLD, NEAR));

        p.fieldFn = (v, f, d, b, s) -> {
            s.chunk(0, 0, 1f);
            throw new IllegalStateException("field bug");
        };
        MapFieldResult failed = MapLayerRegistry.queryField("fake", VIEWER, SMOG, OVERWORLD, NEAR);
        assertTrue(failed.failed());
        assertTrue(failed.isEmpty(), "partial output is discarded");
    }

    @Test
    void aProviderWithoutFieldsAnswersNothing() {
        MapLayerRegistry.register(new MapLayerProvider() {
            @Override
            public String modId() {
                return "plain";
            }

            @Override
            public List<MapLayerInfo> layers() {
                return List.of();
            }

            @Override
            public void query(MapViewer viewer, ResourceKey<Level> d, MapBounds bounds, MapLayerSink sink) {
            }
        });
        assertTrue(MapLayerRegistry.fields().isEmpty());
        assertTrue(MapLayerRegistry.ranges("plain", VIEWER).isEmpty());
        assertTrue(MapLayerRegistry.system("plain", VIEWER).isEmpty());
    }

    @Test
    void measuredEventsReachListenersAndNeverPrintTheViewer() {
        List<FieldMeasured> seen = new ArrayList<>();
        Consumer<FieldMeasured> bad = m -> {
            throw new IllegalStateException("listener bug");
        };
        Consumer<FieldMeasured> good = m -> {
            if (m.field().equals(SMOG)) {
                seen.add(m);
            }
        };
        MapEvents.onFieldMeasured(bad);
        MapEvents.onFieldMeasured(good);
        UUID player = UUID.randomUUID();
        try {
            MapEvents.fireMeasured(player, SMOG, OVERWORLD, 3, -4, 99);
            assertEquals(1, seen.size());
            assertEquals(MapEvents.MAX_MEASURE_RADIUS, seen.get(0).radiusChunks());
            assertEquals(player, seen.get(0).viewer());
            assertFalse(seen.get(0).toString().contains(player.toString()));
        } finally {
            assertTrue(MapEvents.removeMeasuredListener(bad));
            assertTrue(MapEvents.removeMeasuredListener(good));
        }
        MapEvents.fireMeasured(player, SMOG, OVERWORLD, 0, 0, 0);
        assertEquals(1, seen.size());
        assertThrows(IllegalArgumentException.class, () -> MapEvents.fireMeasured(null, SMOG, OVERWORLD, 0, 0, 0));
        assertEquals(0, new FieldMeasured(player, SMOG, OVERWORLD, 0, 0, -3).radiusChunks());
        MapEvents.fireMeasured((FieldMeasured) null);
    }
}
