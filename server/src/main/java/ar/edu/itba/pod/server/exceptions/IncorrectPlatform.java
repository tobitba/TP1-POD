package ar.edu.itba.pod.server.exceptions;

public class IncorrectPlatform extends IllegalArgumentException {
    public IncorrectPlatform(int platformId, String trainId) {
        super("Platform %d was not assigned to train %s".formatted(platformId, trainId));
    }
}
