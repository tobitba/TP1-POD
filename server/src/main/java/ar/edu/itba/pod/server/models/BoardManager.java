package ar.edu.itba.pod.server.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;

public class BoardManager {
    private final CopyOnWriteArrayList<Platform> platforms;

    public BoardManager(CopyOnWriteArrayList<Platform> platforms) {
        this.platforms = platforms;
    }

    public void update() {

    }

    public List<shared.PlatformMessage> getBoard() {
        List<shared.PlatformMessage> board = new ArrayList<>();
        platforms.forEach(platform -> board.add(platform.toMessage()));
        return board;
    }
}
