package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.ArgumentValues;
import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.reports.ReportServiceGrpc;
import ar.edu.itba.pod.grpc.reports.WaitingTrainsResponse;
import com.google.protobuf.Empty;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannel;
import shared.TrainMessage;
import ar.edu.itba.pod.grpc.reports.HistoryResponse;
import shared.PlatformMessage;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ReportsClient extends Client{

    public static void main(String[] args){
        ReportsClient client = new ReportsClient();

        try {
            client.run(client.getChannel());
        }
        catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        client.shutdown();
    }

    @Override
    public void run(ManagedChannel channel) throws RuntimeException {
        ReportServiceGrpc.ReportServiceBlockingStub stub = ReportServiceGrpc.newBlockingStub(channel);

        final String action = System.getProperty(Arguments.ACTION);

        String outPath = System.getProperty(Arguments.OUT_PATH);

        switch (action) {
            case ArgumentValues.WAITING -> getWaitingTrains(stub, outPath);
            case ArgumentValues.LEFT -> getLeftTrains(stub,outPath);
            default -> System.out.printf(Messages.UNKNOWN_ACTION, action);
        }
    }

    private void getWaitingTrains(ReportServiceGrpc.ReportServiceBlockingStub stub, String outPath){
        WaitingTrainsResponse waitingTrainsResponse = stub.waitingTrains(Empty.newBuilder().build());

        List<TrainMessage> waitingTrains = waitingTrainsResponse.getTrainsList();
        try (FileWriter writer = new FileWriter(outPath)) {
            for (TrainMessage trainMessage : waitingTrains) {
                String size = SizeMapper.toString(trainMessage.getSize());
                String traction = trainMessage.getHasDoubleTraction()? Messages.DOUBLE_TRAIN: Messages.SINGLE_TRAIN;
                String line = traction + String.format(Messages.WAITING_TRAIN, trainMessage.getId(), size, trainMessage.getOccupancy());
                writer.write(line + "\n");
            }
        }
        catch (IOException e) {
            System.out.printf(Messages.FILE_WRITER_ERROR, outPath, e.getMessage());
        }
    }

    private void getLeftTrains(ReportServiceGrpc.ReportServiceBlockingStub stub, String outPath){
        String platform = System.getProperty(Arguments.PLATFORM);
        HistoryResponse historyResponse;

        if (platform == null){
            historyResponse = stub.history(null);
        }
        else {
            int platformId = Integer.parseInt(platform);
            historyResponse = stub.history(Int32Value.of(platformId));

        }
        List<PlatformMessage> platforms = historyResponse.getPlatformsHistoryList();

        try (FileWriter writer = new FileWriter(outPath)) {
            for (PlatformMessage platformMessage : platforms) {
                TrainMessage trainMessage = platformMessage.getTrain();
                String line = String.format(Messages.TRAIN_LOAD,
                        trainMessage.getHasDoubleTraction()? Messages.DOUBLE_TRAIN: Messages.SINGLE_TRAIN,
                        trainMessage.getId(),
                        SizeMapper.toString(trainMessage.getSize()),
                        platformMessage.getId(),
                        SizeMapper.toString(platformMessage.getSize()),
                        trainMessage.getOccupancy()
                );
                writer.write(line);
            }
        } catch (IOException e) {
            System.out.printf(Messages.FILE_WRITER_ERROR, outPath, e.getMessage());
        }
    }
}
