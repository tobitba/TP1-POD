package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.reports.ReportServiceGrpc;
import ar.edu.itba.pod.server.models.Train;
import ar.edu.itba.pod.server.models.TrainStation;
import com.google.protobuf.Empty;
import com.google.protobuf.Int32Value;
import io.grpc.stub.StreamObserver;
import ar.edu.itba.pod.grpc.reports.WaitingTrainsResponse;
import ar.edu.itba.pod.grpc.reports.HistoryResponse;
import shared.TrainMessage;

import java.util.NoSuchElementException;
import java.util.Queue;

public class ReportsServant extends ReportServiceGrpc.ReportServiceImplBase {

    private final TrainStation trainStation;

    public ReportsServant(TrainStation trainStation) {
        this.trainStation = trainStation;
    }

    @Override
    public void waitingTrains(Empty request, StreamObserver<WaitingTrainsResponse> responseObserver) {
        // TODO: this should be class Train
        Queue<TrainMessage> waitingTrains = trainStation.getWaitingTrains();
        if (waitingTrains.isEmpty()) {
            throw new NoSuchElementException("No waiting trains found");
        }
        WaitingTrainsResponse.Builder builder = WaitingTrainsResponse.newBuilder();

        for (TrainMessage train : waitingTrains) {
            TrainMessage trainMessage = TrainMessage.newBuilder()
                    .setId(train.getId())
                    .setSize(train.getSize())
                    .setOccupancy(train.getOccupancy())
                    .setHasDoubleTraction(train.getHasDoubleTraction())
                    .build();
            builder.addTrains(trainMessage);
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void history(Int32Value request, StreamObserver<HistoryResponse> responseObserver){
        // TODO: implement
        responseObserver.onNext(HistoryResponse.newBuilder().build());
        responseObserver.onCompleted();
    }
}
