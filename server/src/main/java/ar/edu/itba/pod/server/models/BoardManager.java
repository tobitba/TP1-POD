package ar.edu.itba.pod.server.models;


import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CopyOnWriteArrayList;

import ar.edu.itba.pod.grpc.board.Board;
import shared.PlatformMessage;

public class BoardManager {
    // TODO: check concurrency for observers list
    private final List<StreamObserver<Board>> observers = new ArrayList<>();

    public void update(List<PlatformMessage> platformMessages) {
        if(!observers.isEmpty()) {
            Thread thread = new Thread(() -> {
                Board board = getBoard(platformMessages);
                for (StreamObserver<Board> observer : observers) {
                    observer.onNext(board);
                }
            });
            thread.start();
        }
    }

    public void setAnnouncement(Platform platform, String announcement, List<PlatformMessage> platformMessages) {
        platform.setAnnouncement(announcement);
        update(platformMessages);
    }

    public void addObserver(StreamObserver<Board> observer) {
        observers.add(observer);
    }

    public void removeObserver(StreamObserver<Board> observer) {
        observers.remove(observer);
    }

    public Board getBoard(List<PlatformMessage> platformMessages) {
        return Board.newBuilder().addAllPlatforms(platformMessages).build();
    }
}
