#!/bin/sh
# Starts the dev server (LOADER=neoforge|fabric) on a fresh world, waits until it is up or has failed (hang watchdog,
# max 10 min), kills it, prints a summary. Log: build-server-<loader>.log
cd "$(dirname "$0")/.."
LOADER=${LOADER:-neoforge}
case $LOADER in
	# this checkout's own game only: other checkouts run at the same time
	neoforge) PROC="fml\.modFolders=growling_man%%$(printf '%s' "$PWD" | sed 's/[.+]/\\&/g')/" ;;
	fabric) PROC="fabric\.dli\.config=.*$(basename "$PWD" | sed 's/ /@@0020/g; s/[.+]/\\&/g')/" ;;
	*) echo "LOADER must be neoforge or fabric"; exit 2 ;;
esac
# its own port (PORT=...): dev servers of other projects take 25565
PORT=${PORT:-25630}
LOG=build-server-$LOADER.log
pkill -f "$PROC" 2>/dev/null
mkdir -p $LOADER/run && echo "eula=true" > $LOADER/run/eula.txt
if [ -f $LOADER/run/server.properties ]; then
	sed -i.bak "s/^server-port=.*/server-port=$PORT/" $LOADER/run/server.properties && rm -f $LOADER/run/server.properties.bak
else
	echo "server-port=$PORT" > $LOADER/run/server.properties
fi
rm -rf $LOADER/run/world $LOG
. tools/watchdog.sh
kill_dev() { pkill -f "$PROC" 2>/dev/null; }
./gradlew :$LOADER:runServer --console=plain < /dev/null > $LOG 2>&1 &
wait_started $LOG
code=$?
sleep 3
pkill -f "$PROC" 2>/dev/null; sleep 2; pkill -9 -f "$PROC" 2>/dev/null
wait 2>/dev/null
grep -E 'Done \(|Minecraft Crash Report|Failed to start|Registry loading errors|FAILED TO BIND' $LOG | head -3
echo "--- errors"
grep -E '/(ERROR|FATAL)\]|\[.*(ERROR|FATAL).*\]|Caused by|Exception:' $LOG | sed -E 's/^\[[^]]*\] //' | cut -c1-300 | sort | uniq -c | sort -rn | head -${1:-40}
[ $code -eq 0 ] && grep -q 'Done (' $LOG
