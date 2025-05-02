package ar.edu.itba.pod.server.models;


import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CopyOnWriteArrayList;

import ar.edu.itba.pod.grpc.board.Board;

public class BoardManager {
    private final CopyOnWriteArrayList<Platform> platforms;
    //TODO: check concurrency for observers list
    private final List<StreamObserver<Board>> observers = new ArrayList<>();

//    public BoardManager(CopyOnWriteArrayList<Platform> platforms) {
    public BoardManager() {
        this.platforms = null;
    }

    public void update() {
        if(!observers.isEmpty()) {
            Thread thread = new Thread(() -> {
                Board board = getBoard();
                for (StreamObserver<Board> observer : observers) {
                    observer.onNext(board);
                }
            });
            thread.start();
        }
    }

    public void setAnnouncement(int platformId, String announcement) {
        if (platformId <= 0 || platformId > platforms.size()) {
            throw new NoSuchElementException("There is no platform with id %d".formatted(platformId));
        }
        platforms.get(platformId - 1).setAnnouncement(announcement);
        update();

    }

    public void addObserver(StreamObserver<Board> observer) {
        observers.add(observer);
    }

    public void removeObserver(StreamObserver<Board> observer) {
        observers.remove(observer);
    }

    public Board getBoard() {
        List<shared.PlatformMessage> board = new ArrayList<>();
        platforms.forEach(platform -> board.add(platform.toMessage()));
        return Board.newBuilder().addAllPlatforms(board).build();
    }
}
