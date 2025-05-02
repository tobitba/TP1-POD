package ar.edu.itba.pod.server.exceptions;

public class TrainAlreadyInPlatform extends IllegalStateException {
    public TrainAlreadyInPlatform() {
        super("Train already in platform");
    }
}
