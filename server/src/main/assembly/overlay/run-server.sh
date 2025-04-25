#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.server.Server"

java -cp 'lib/jars/*' "$MAIN_CLASS" "$@"
