package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.Arguments;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.concurrent.TimeUnit;

public abstract class Client {
    private final ManagedChannel channel;

    public Client() {
        channel = ManagedChannelBuilder.forTarget(System.getProperty(Arguments.SERVER_ADDRESS))
                .usePlaintext()
                .build();
    }

    abstract public void run(ManagedChannel channel) throws InterruptedException, RuntimeException;

    public ManagedChannel getChannel() {
        return channel;
    }

    public void shutdown() {
        try {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            System.out.println(e.getMessage());
        }
    }
}
