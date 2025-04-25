package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.interceptors.GlobalExceptionHandlerInterceptor;
import ar.edu.itba.pod.server.models.TrainStation;
import ar.edu.itba.pod.server.servants.PlatformAdminServant;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Server {
    private static Logger logger = LoggerFactory.getLogger(Server.class);

    public static void main(String[] args) throws InterruptedException, IOException {
        logger.info(" Server Starting ...");

        TrainStation trainStation = new TrainStation();
        int port = 50051;
        io.grpc.Server server = ServerBuilder.forPort(port)
                .addService(new PlatformAdminServant(trainStation))
                .intercept(new GlobalExceptionHandlerInterceptor())
                .build();
        server.start();
        logger.info("Server started, listening on " + port);
        server.awaitTermination();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down gRPC server since JVM is shutting down");
            server.shutdown();
            logger.info("Server shut down");
        }));
    }
}
