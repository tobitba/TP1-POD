package ar.edu.itba.pod.server.exceptions;

public class PlatformClosed extends IllegalStateException {
    public PlatformClosed(final int platformId) {
        super("Platform %d is closed".formatted(platformId));
    }
}
