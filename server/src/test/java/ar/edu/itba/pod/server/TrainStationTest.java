package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.models.AlertManager;
import ar.edu.itba.pod.server.models.BoardManager;
import ar.edu.itba.pod.server.models.TrainStation;

public abstract class TrainStationTest {
    protected final BoardManager boardManager = new BoardManager();
    protected final AlertManager alertManager = new AlertManager();
    protected final TrainStation trainStation = new TrainStation(boardManager, alertManager);
}
