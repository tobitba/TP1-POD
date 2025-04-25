package ar.edu.itba.pod.server.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListSet;

public class BoardManager {
    private final Map<shared.Size, ConcurrentSkipListSet<Platform>> platforms;

    public BoardManager(Map<shared.Size, ConcurrentSkipListSet<Platform>> platforms) {
        this.platforms = platforms;
    }

    public void update(){

    }

    public List<shared.PlatformMessage> getBoard(){
        List<shared.PlatformMessage> board = new ArrayList<>();
        platforms.forEach((size, sizePlatforms) ->
                sizePlatforms.forEach(platform -> board.add(platform.toMessage())));
        return board;
    }
}
