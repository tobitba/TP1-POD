package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.board.Board;
import ar.edu.itba.pod.grpc.board.BoardServiceGrpc;
import ar.edu.itba.pod.server.models.BoardManager;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;

public class BoardServant extends BoardServiceGrpc.BoardServiceImplBase {

    private final BoardManager boardManager;

    public BoardServant(BoardManager boardManager) {
        this.boardManager = boardManager;
    }

    @Override
    public void snapshot(Empty request, StreamObserver<Board> responseObserver) {
        responseObserver.onNext(boardManager.getBoard());
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<ar.edu.itba.pod.grpc.board.AnnouncementMessage> liveBoard(StreamObserver<Board> responseObserver) {
        responseObserver.onNext(boardManager.getBoard());
        boardManager.addObserver(responseObserver);
        return new StreamObserver<>() {
            @Override
            public void onNext(ar.edu.itba.pod.grpc.board.AnnouncementMessage announcementMessage) {
                try {
                    boardManager.setAnnouncement(announcementMessage.getPlatformId(),announcementMessage.getAnnouncement());
                }catch (Exception e){
                    boardManager.removeObserver(responseObserver);
                    throw e;
                }

            }

            @Override
            public void onError(Throwable throwable) {
                boardManager.removeObserver(responseObserver);
            }

            @Override
            public void onCompleted() {
                boardManager.removeObserver(responseObserver);
            }
        };
    }
}
