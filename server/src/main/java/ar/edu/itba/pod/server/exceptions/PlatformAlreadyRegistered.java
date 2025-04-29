package ar.edu.itba.pod.server.exceptions;

public class PlatformAlreadyRegistered extends RuntimeException {
    public PlatformAlreadyRegistered(final int platformId) { super("Platform with id %d is already registered".formatted(platformId));}
}
