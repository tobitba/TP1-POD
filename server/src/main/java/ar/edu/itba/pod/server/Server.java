package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.interceptors.GlobalExceptionHandlerInterceptor;
import ar.edu.itba.pod.server.models.AlertManager;
import ar.edu.itba.pod.server.models.BoardManager;
import ar.edu.itba.pod.server.models.TrainStation;
import ar.edu.itba.pod.server.servants.*;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Server {
    private static Logger logger = LoggerFactory.getLogger(Server.class);

    public static void main(String[] args) throws InterruptedException, IOException {
        logger.info(" Server Starting ...");
        BoardManager boardManager = new BoardManager();
        AlertManager alertManager = new AlertManager();
        TrainStation trainStation = new TrainStation(boardManager, alertManager);
        int port = System.getProperty("port") != null ? Integer.parseInt(System.getProperty("port")) : 50051;
        io.grpc.Server server = ServerBuilder.forPort(port)
                .addService(new PlatformAdminServant(trainStation))
                .addService(new TrainAdminServant(trainStation))
                .addService(new BoardServant(trainStation))
                .addService(new AlertServant(trainStation))
                .addService(new ReportsServant(trainStation))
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
