package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.ArgumentValues;
import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.client.utils.PlatformAlertFormatter;
import ar.edu.itba.pod.grpc.alert.AlertServiceGrpc;
import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;

public class AlertClient extends Client {

    public static void main(String[] args){
        AlertClient client = new AlertClient();

        try {
            client.run(client.getChannel());
        }
        catch (InterruptedException | RuntimeException e){
            System.out.println(e.getMessage());
        }

        client.shutdown();
    }

    @Override
    public void run(ManagedChannel channel) throws InterruptedException, RuntimeException{

        AlertServiceGrpc.AlertServiceBlockingStub stub = AlertServiceGrpc.newBlockingStub(channel);
        AlertServiceGrpc.AlertServiceStub asyncStub = AlertServiceGrpc.newStub(channel);

        final String action = System.getProperty(Arguments.ACTION);

        final int platform = Integer.parseInt(System.getProperty(Arguments.PLATFORM));

        switch (action){
            case ArgumentValues.REGISTER: {
                CountDownLatch latch = new CountDownLatch(1);
                StreamObserver<PlatformAlert> streamObserver = new StreamObserver<>() {
                    @Override
                    public void onNext(PlatformAlert notification) {
                        System.out.println(PlatformAlertFormatter.format(notification));
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        System.out.println(throwable.getMessage());
                        latch.countDown();
                    }

                    @Override
                    public void onCompleted() {
                        latch.countDown();
                    }
                };
                asyncStub.register(Int32Value.of(platform), streamObserver);
                latch.await();
                break;
            }
            case ArgumentValues.UNREGISTER: {
                PlatformAlert platformAlert = stub.unregister(Int32Value.of(platform));
                System.out.println(PlatformAlertFormatter.format(platformAlert));
                break;
            }
            default:
                System.out.printf(Messages.UNKNOWN_ACTION, action);
        }
    }
}
