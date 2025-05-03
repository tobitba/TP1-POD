package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.board.Board;
import ar.edu.itba.pod.grpc.board.BoardServiceGrpc;
import ar.edu.itba.pod.server.models.BoardManager;
import ar.edu.itba.pod.server.models.TrainStation;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;

public class BoardServant extends BoardServiceGrpc.BoardServiceImplBase {

    private final TrainStation trainStation;

    public BoardServant(TrainStation trainStation) {
        this.trainStation = trainStation;
    }

    @Override
    public void snapshot(Empty request, StreamObserver<Board> responseObserver) {
        responseObserver.onNext(trainStation.getBoard());
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<ar.edu.itba.pod.grpc.board.AnnouncementMessage> liveBoard(StreamObserver<Board> responseObserver) {
        responseObserver.onNext(trainStation.getBoard());
        trainStation.addBoardObserver(responseObserver);
        return new StreamObserver<>() {
            @Override
            public void onNext(ar.edu.itba.pod.grpc.board.AnnouncementMessage announcementMessage) {
                try {
                    trainStation.setBoardAnnouncement(announcementMessage.getPlatformId(),announcementMessage.getAnnouncement());
                }catch (Exception e){
                    trainStation.removeBoardObserver(responseObserver);
                    throw e;
                }

            }

            @Override
            public void onError(Throwable throwable) {
                trainStation.removeBoardObserver(responseObserver);
            }

            @Override
            public void onCompleted() {
                trainStation.removeBoardObserver(responseObserver);
            }
        };
    }
}
