/**
 * Start-up problem reports of the Neroland 2 modpack, sent to the pack's own Sentry project.
 *
 * <p>Does nothing at all unless the pack's marker file {@code config/neroland-2-pack.properties} is there. Only
 * problems from before a world is joined are reported, and everything is cleaned of personal data first
 * ({@link za.co.neroland.nerolandcore.telemetry.pack.PackScrubber}). See {@code PRIVACY.md}.</p>
 */
package za.co.neroland.nerolandcore.telemetry.pack;
