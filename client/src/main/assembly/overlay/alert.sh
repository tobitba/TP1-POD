#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.client.AlertClient"

java "$@" -cp 'lib/jars/*' "$MAIN_CLASS"