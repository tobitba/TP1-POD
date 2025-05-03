package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.board.BoardServiceGrpc;
import ar.edu.itba.pod.grpc.board.Board;
import ar.edu.itba.pod.grpc.board.AnnouncementMessage;
import com.google.protobuf.Empty;
import io.grpc.Channel;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;

import java.util.Scanner;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

import static ar.edu.itba.pod.client.constants.ArgumentValues.*;
import static ar.edu.itba.pod.client.constants.Messages.*;

public class BoardClient extends Client {

    public static void main(String[] args) {
        BoardClient client = new BoardClient();

        try {
            client.run(client.getChannel());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        client.shutdown();
    }

    @Override
    public void run(ManagedChannel channel) {
        String action = System.getProperty(Arguments.ACTION);
        switch (action) {
            case SNAPSHOT -> snapshot(channel);
            case LIVE -> liveBoard(channel);
            default -> System.out.printf(Messages.UNKNOWN_ACTION, action);
        }
    }

    private void snapshot(Channel channel) {
        BoardServiceGrpc.BoardServiceBlockingStub stub = BoardServiceGrpc.newBlockingStub(channel);
        Board board = stub.snapshot(Empty.getDefaultInstance());
        printBoard(board, false);
    }

    private void liveBoard(Channel channel) {
        BoardServiceGrpc.BoardServiceStub stub = BoardServiceGrpc.newStub(channel);
        final AtomicBoolean error = new AtomicBoolean(false);
        Semaphore semaphore = new Semaphore(0);
        StreamObserver<AnnouncementMessage> requestObserver = stub.liveBoard(responseObserver(error, semaphore));
        readAnnouncements(semaphore, error, requestObserver);
    }

    private StreamObserver<Board> responseObserver(AtomicBoolean error, Semaphore semaphore) {
        return new StreamObserver<>() {
            @Override
            public void onNext(Board board) {
                printLiveBoard(board);
                semaphore.release(1);
            }

            @Override
            public void onError(Throwable throwable) {
                error.set(true);
                System.out.println(throwable.getMessage());
                semaphore.release(1);
            }

            @Override
            public void onCompleted() {
                //Should never happen
                error.set(true);
                semaphore.release(1);
            }
        };
    }

    private void readAnnouncements(Semaphore semaphore, AtomicBoolean error, StreamObserver<AnnouncementMessage> requestObserver) {
        Scanner scanner = new Scanner(System.in);
        while (!error.get()) {
            String[] split = scanner.nextLine().split(" ", 2);
            int platformId;
            String announcement;
            try {
                platformId = Integer.parseInt(split[0]);
                announcement = split[1];
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                throw new IllegalArgumentException("Bad syntax for number and announcement");
            }
            requestObserver.onNext(AnnouncementMessage.newBuilder().setPlatformId(platformId).setAnnouncement(announcement).build());
            try {
                semaphore.drainPermits();
                semaphore.acquire(1);
            } catch (InterruptedException ignored) {
            }
        }
    }


    private void printBoard(Board board, boolean printAnnouncements) {
        System.out.println(BOARD_HEADER);
        board.getPlatformsList().forEach(platform -> System.out.printf(BOARD_FORMAT,
                platform.getId(),
                SizeMapper.toString(platform.getSize()),
                platformStatus(platform),
                getFormattedAnnouncement(printAnnouncements, platform))
        );
    }

    private void printLiveBoard(Board board) {
        System.out.println(LIVE_BOARD);
        printBoard(board, true);
        System.out.println(END_LIVE_BOARD);
        System.out.print(SET_ANNOUNCEMENT);
    }

    private String platformStatus(shared.PlatformMessage platform) {
        if (platform.getIsOpen()) {
            return platform.hasTrain() ? getFormattedTrain(platform.getTrain()) : IDLE;
        }
        return CLOSED;
    }

    private String getFormattedTrain(shared.TrainMessage train) {
        String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
        return TRAIN.formatted(trainTraction, train.getId(), SizeMapper.toString(train.getSize()));
    }

    private String getFormattedAnnouncement(boolean printAnnouncements, shared.PlatformMessage platform) {
        String announcement;
        if (printAnnouncements && !(announcement = platform.getAnnouncement()).isEmpty()) {
            return ANNOUNCEMENT.formatted(announcement);
        }
        return "";
    }
}
