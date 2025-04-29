package ar.edu.itba.pod.server.exceptions;

public class PlatformNotRegistered extends RuntimeException {
    public PlatformNotRegistered(final int platformId) {super("Platform with id %d is not registered".formatted(platformId));}
}
