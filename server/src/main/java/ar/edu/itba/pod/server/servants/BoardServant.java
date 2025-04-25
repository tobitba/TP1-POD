package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.board.Board;
import ar.edu.itba.pod.grpc.board.BoardServiceGrpc;
import ar.edu.itba.pod.server.models.BoardManager;
import com.google.protobuf.Empty;
import com.google.protobuf.StringValue;
import io.grpc.stub.StreamObserver;

public class BoardServant extends BoardServiceGrpc.BoardServiceImplBase {

    private final BoardManager boardManager;

    public BoardServant(BoardManager boardManager) {
        this.boardManager = boardManager;
    }

    @Override
    public void snapshot(Empty request, StreamObserver<Board> responseObserver) {
        responseObserver.onNext(Board.newBuilder().addAllPlatforms(boardManager.getBoard()).build());
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<StringValue> liveBoard(StreamObserver<Board> responseObserver) {
        return super.liveBoard(responseObserver);
    }
}
