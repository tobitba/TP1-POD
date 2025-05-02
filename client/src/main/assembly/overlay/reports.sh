#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.client.ReportsClient"

java "$@" -cp 'lib/jars/*' "$MAIN_CLASS"