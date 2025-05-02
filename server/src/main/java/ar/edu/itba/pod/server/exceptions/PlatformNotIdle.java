package ar.edu.itba.pod.server.exceptions;

public class PlatformNotIdle extends RuntimeException{
    public PlatformNotIdle(final int platformId) {
       super("Platform %d is busy".formatted(platformId));
    }
}
