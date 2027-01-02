package za.co.neroland.nerolandcore.telemetry;

/** Lets tests in other packages ask whether telemetry would take a failure for Core's own. */
public final class TelemetryProbe {

    private TelemetryProbe() {
    }

    public static boolean touchesCore(Throwable thrown) {
        return NerolandCoreTelemetry.touchesNeroland(thrown);
    }
}
