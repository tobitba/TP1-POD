# TPE1-POD

## Train Station

This project is a thread-safe system with the purpose of managing passengers arriving at a train station, implementing real-time notifications and reporting on passenger loading and unloading to date.

## Installation

To compile the project, run the following command on the root folder:

`mvn clean package`

## Running the server

To run the server, execute the following command on the root folder:

`./run server run-server.sh -Dport=<PORT>`

Where PORT is the port number where the server will run. Defaults to 50051.

## Running the clients

To run each client, execute the following command on the root folder:

`./run client <scriptName> -DserverAddress=[IP:PORT] -Daction=<actionName> [additional arguments...]"`

Where IP and PORT are the IP and port of the server

scriptName is the name of the .sh file for each client, detailed below with the corresponding actionName and arguments for each action.

### Platform Admin Client

The Platform Admin Client has 3 different actions.

Add platform:

`./run client platform.sh -DserverAddress=[IP:PORT] -Daction=add -Dsize=[S|M|L]"`

Check platform status:

`./run client platform.sh -DserverAddress=[IP:PORT] -Daction=status -Dplatform=<platformId>"`

Toggle platform status:

`./run client platform.sh -DserverAddress=[IP:PORT] -Daction=toggle -Dplatform=<platformId>"`

### Train Admin Client

The Train Admin Client has 3 different actions.

Request a platform or check request status:

`./run client train.sh -DserverAddress=[IP:PORT] -Daction=request -Did=<trainId> -Dsize=[S|M|L] -Doccupancy=<numberOfPassengers>"`

Proceed to a platform and unload passengers:

`./run client train.sh -DserverAddress=[IP:PORT] -Daction=proceed -Did=<trainId> -Dplatform=<platformId>"`

Load passengers and free the platform:

`./run client train.sh -DserverAddress=[IP:PORT] -Daction=depart -Did=<trainId> -Dplatform=<platformId> -Doccupancy=<numberOfPassengers>"`

### Board Client

The Board Client has 2 actions.

Get arrival and departures board:

`./run client board.sh -DserverAddress=[IP:PORT] -Daction=snapshot"`

Get live arrival and departures board and publish announcements:

`./run client board.sh -DserverAddress=[IP:PORT] -Daction=live"`

### Alert Client

The Alert Client has 2 actions.

Register to a platform to receive notifications:

`./run client alert.sh -DserverAddress=[IP:PORT] -Daction=register -Dplatform=<platformId>"`

Unregister to a platform:

`./run client alert.sh -DserverAddress=[IP:PORT] -Daction=unregister -Dplatform=<platformId>"`

### Reports Client

The Reports Client has 2 actions.

Get a report of the trains that are waiting for a platform and have not unload passengers:

`./run client reports.sh -DserverAddress=[IP:PORT] -Daction=waiting -DoutPath=<pathToFile>"`

Get a report of the trains that loaded passengers and left the station:

`./run client reports.sh -DserverAddress=[IP:PORT] -Daction=left -DoutPath=<pathToFile>"`

## Tests

To run the tests, run the following command on the root folder:

`mvn test"`

