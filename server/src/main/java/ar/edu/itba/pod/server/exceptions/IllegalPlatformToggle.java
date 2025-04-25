package ar.edu.itba.pod.server.exceptions;

public class IllegalPlatformToggle extends RuntimeException{
    public IllegalPlatformToggle(final int platformId) {
       super("Platform with id %d is busy".formatted(platformId));
    }
}
