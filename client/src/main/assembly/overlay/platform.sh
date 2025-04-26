#!/bin/sh

MAIN_CLASS="ar.edu.itba.pod.client.PlatformAdminClient"

java "$@" -cp 'lib/jars/*' "$MAIN_CLASS"