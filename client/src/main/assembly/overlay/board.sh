#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.client.BoardClient"

java "$@" -cp 'lib/jars/*' "$MAIN_CLASS"