#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.client.TrainAdminClient"

java "$@" -cp 'lib/jars/*' "$MAIN_CLASS"