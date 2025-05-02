package ar.edu.itba.pod.server.exceptions;

import java.util.NoSuchElementException;

public class PlatformDoesNotExist extends NoSuchElementException {
    public PlatformDoesNotExist(final int platformId) {
        super("Platform %d does not exist".formatted(platformId));
    }
}
