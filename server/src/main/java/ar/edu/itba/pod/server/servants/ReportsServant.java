package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.reports.ReportServiceGrpc;
import ar.edu.itba.pod.server.models.Pair;
import ar.edu.itba.pod.server.models.Platform;
import ar.edu.itba.pod.server.models.Train;
import ar.edu.itba.pod.server.models.TrainStation;
import com.google.protobuf.Empty;
import com.google.protobuf.Int32Value;
import io.grpc.stub.StreamObserver;
import ar.edu.itba.pod.grpc.reports.WaitingTrainsResponse;
import ar.edu.itba.pod.grpc.reports.HistoryResponse;
import shared.PlatformMessage;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Queue;

public class ReportsServant extends ReportServiceGrpc.ReportServiceImplBase {

    private final TrainStation trainStation;

    public ReportsServant(TrainStation trainStation) {
        this.trainStation = trainStation;
    }

    @Override
    public void waitingTrains(Empty request, StreamObserver<WaitingTrainsResponse> responseObserver) {
        Queue<Train> waitingTrains = trainStation.getWaitingTrains();
        if (waitingTrains.isEmpty()) {
            throw new NoSuchElementException("No waiting trains found");
        }
        WaitingTrainsResponse.Builder builder = WaitingTrainsResponse.newBuilder();

        for (Train train : waitingTrains) {
            builder.addTrains(train.toMessage());
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void history(Int32Value request, StreamObserver<HistoryResponse> responseObserver){
        Collection<Pair<Train, Platform>> pairs = trainStation.getTrainHistory();
        if (pairs.isEmpty()) {
            throw new NoSuchElementException("No trains that left the station found");
        }
        int platformId = request.getValue();

        HistoryResponse.Builder builder = HistoryResponse.newBuilder();

        for (Pair<Train, Platform> pair : pairs) {
            Platform platform = pair.right();
            if (platformId == 0 || platformId == platform.getId()){
                Train train = pair.left();
                PlatformMessage.Builder platformMessage = PlatformMessage.newBuilder();
                platformMessage.setId(platform.getId()).setSize(platform.getSize());
                platformMessage.setTrain(train.toMessage());
                builder.addPlatformsHistory(platformMessage.build());
            }
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
}
