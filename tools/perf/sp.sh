#!/bin/bash
# Records the running singleplayer client (its integrated server runs on "Server thread", so the same
# per-mod report works). No file names to type: dump picks one, report defaults to the newest.
#   tools/perf/sp.sh wait [30m] [tag]    wait for the game to start here, record from then on, save on exit, report
#   tools/perf/sp.sh wait --pid PID [30m] [tag]   the same for a JVM with another game folder (a throwaway client)
#   tools/perf/sp.sh start               start recording the running game (once per launch)
#   tools/perf/sp.sh dump [10m] [tag]    save the recording (optionally only the last 10m) and build the report
#   tools/perf/sp.sh report [file.jfr]   rebuild a report (default: newest perf/recordings/sp-*.jfr)
#   tools/perf/sp.sh stop                stop recording
#   tools/perf/sp.sh deep [60] | off     deep level of the pack's tick hooks for N seconds (perf.md 3.8); dump after it
#   tools/perf/sp.sh launch-args [off|check]  print the Java argument that records from launch (perf.md 3.9), or how
#                                        to take it out again; check says whether the instance has it now
# Reports: perf/reports/<name>.md (feature_writeup/perf.md 3.7) and .html. Only PIDs are ever printed or read: a
# client's java command line holds its login token.
cd "$(dirname "$0")/../.." || exit 1
DIR=$(pwd -P)
CMD=$1
shift

# A recording from launch (launch-args) is always written to the same file; give it its own name before reporting, so
# the next launch does not overwrite it.
LAUNCH_OUT=perf/recordings/sp-launch-exit.jfr
keep_launch() {
    if [ -s "$LAUNCH_OUT" ]; then
        NEW="perf/recordings/sp-$(date -r "$LAUNCH_OUT" +%Y%m%d-%H%M%S)-launch-exit.jfr"
        mv "$LAUNCH_OUT" "$NEW"
        echo "Launch recording kept as $NEW"
    fi
}

report() {
    [ -z "$1" ] && keep_launch
    REC=${1:-$(ls -t perf/recordings/sp-*.jfr 2>/dev/null | head -n 1)}
    if [ -z "$REC" ] || [ ! -f "$REC" ]; then
        echo "No recording found${1:+ at $1}. Run: tools/perf/sp.sh dump"
        exit 1
    fi
    python3 tools/perf/perf_report.py "$REC" --mods mods
}

if [ "$CMD" = report ]; then
    report "$1"
    exit
fi

if [ "$CMD" = launch-args ]; then
    # Records from JVM start, so mod construction, the first resource reload and everything after it are covered
    # (feature_writeup/perf.md 3.9). The argument goes into the launcher's Java arguments for this instance; this tool
    # never edits the launcher's files, it only prints the step and reads whether the argument is there.
    mkdir -p perf/recordings
    ARGS="-XX:FlightRecorderOptions=stackdepth=256 -XX:StartFlightRecording=name=ce,settings=$DIR/server/perf/ce-server.jfc,disk=true,maxsize=1g,dumponexit=true,filename=$DIR/$LAUNCH_OUT"
    has_args() {
        python3 -c 'import json,sys; a=(json.load(open(sys.argv[1])).get("launcher") or {}).get("javaArguments") or ""; print("yes" if "StartFlightRecording" in a else "no")' instance.json 2>/dev/null || echo "unknown"
    }
    case "$1" in
        off)
            echo "Take this out of the instance's Java arguments again (ATLauncher: the instance's Settings, Java/Minecraft"
            echo "tab, Java Arguments), then restart the game:"
            echo
            echo "  $ARGS"
            echo
            echo "In the instance now: $(has_args)"
            ;;
        check)
            echo "Recording from launch set in the instance: $(has_args)"
            ;;
        *)
            echo "Add this to the instance's Java arguments (ATLauncher: the instance's Settings, Java/Minecraft tab,"
            echo "Java Arguments; keep what is there and add it at the end), then start the game:"
            echo
            echo "  $ARGS"
            echo
            echo "It records as 'ce' from JVM start (dump, deep and stop work as usual; do not also run wait), keeps up to 1 GB"
            echo "(the oldest part goes first, after a few hours of play), and writes $LAUNCH_OUT when the game exits."
            echo "Then: tools/perf/sp.sh report (renames it to sp-<time>-launch-exit.jfr first). Remove it again with:"
            echo "tools/perf/sp.sh launch-args off. In the instance now: $(has_args)"
            ;;
    esac
    exit
fi

WANT_PID=
if [ "$1" = --pid ]; then
    WANT_PID=$2
    shift 2
    case "$WANT_PID" in ''|*[!0-9]*) echo "--pid needs a process number"; exit 1 ;; esac
    [ "$(cat "/proc/$WANT_PID/comm" 2>/dev/null)" = java ] || { echo "No java process $WANT_PID"; exit 1; }
fi

# The client JVM: a java process whose working folder is this instance.
# Only PIDs are printed - the client's full java command line contains its login token.
find_pid() {
    PID=$WANT_PID
    [ -n "$PID" ] && return
    for p in $(ps -eo pid=,comm= | awk '$2=="java" {print $1}'); do
        if [ "$(readlink -f /proc/$p/cwd 2>/dev/null)" = "$DIR" ]; then
            PID=$p
        fi
    done
}
find_jcmd() {
    JCMD="$(dirname "$(readlink -f /proc/$PID/exe)")/jcmd"
    [ -x "$JCMD" ] || JCMD=$(command -v jcmd)
    if [ -z "$JCMD" ]; then
        echo "No jcmd found next to the game's Java or on PATH."
        exit 1
    fi
}
jc() { "$JCMD" "$PID" "$@" | grep -v '^[0-9]*:$'; }

if [ "$CMD" = wait ]; then
    # Replaces the hand-run attach watcher: polls for the client JVM, attaches as early as jcmd answers (mod
    # construction before that is not covered; sp.sh launch-args, row T5, records from launch), keeps the last
    # AGE of recording, and JFR writes it to OUT when the game exits, crashes through System.exit included.
    AGE=${1:-30m}
    TAG=$2
    find_pid
    if [ -n "$PID" ]; then
        echo "The game is already running (pid $PID): recording from now, loading so far is not covered."
    else
        echo "Waiting for the game to start from this instance (Ctrl+C to give up) ..."
        while [ -z "$PID" ]; do
            sleep 0.5
            find_pid
        done
    fi
    find_jcmd
    mkdir -p perf/recordings
    OUT="perf/recordings/sp-$(date +%Y%m%d-%H%M%S)${TAG:+-$TAG}-exit.jfr"
    # the attach listener comes up a moment after launch; stackdepth only applies before JFR's first use
    for _ in $(seq 1 120); do
        if "$JCMD" "$PID" JFR.configure stackdepth=256 > /dev/null 2>&1; then
            break
        fi
        kill -0 "$PID" 2>/dev/null || { echo "The game exited before it could be attached."; exit 1; }
        sleep 0.25
    done
    if jc JFR.check name=ce 2>/dev/null | grep -q 'name=ce'; then
        echo "Already recording (name=ce); use dump instead."
        exit 1
    fi
    jc JFR.start name=ce settings="$DIR/server/perf/ce-server.jfc" disk=true maxage="$AGE" maxsize=1g \
        dumponexit=true filename="$DIR/$OUT" || exit 1
    COND="${OUT%.jfr}.cond.json"
    python3 tools/perf/run_conditions.py "$COND" "$PID" start
    echo "Recording pid $PID (last $AGE kept); saved to $OUT when the game exits."
    while kill -0 "$PID" 2>/dev/null; do
        sleep 2
    done
    python3 tools/perf/run_conditions.py "$COND" "$PID" end
    for _ in $(seq 1 20); do
        [ -s "$OUT" ] && break
        sleep 0.5
    done
    if [ ! -s "$OUT" ]; then
        echo "No recording at $OUT: the JVM was killed (no exit dump). Leftover chunks may be in /tmp/<date>_$PID/."
        exit 1
    fi
    echo "Saved $(du -h "$OUT" | cut -f1) to $OUT"
    report "$OUT"
    exit
fi

find_pid
if [ -z "$PID" ]; then
    echo "The game isn't running from $DIR."
    exit 1
fi
find_jcmd

case "$CMD" in
    start)
        if jc JFR.check name=ce 2>/dev/null | grep -q 'name=ce'; then
            echo "Already recording."
            exit 0
        fi
        # stackdepth only applies before JFR's first use in this launch; later it is ignored with a warning
        jc JFR.configure stackdepth=256 > /dev/null
        jc JFR.start name=ce settings="$DIR/server/perf/ce-server.jfc" disk=true maxage=30m maxsize=512m
        ;;
    dump)
        AGE=$1
        TAG=$2
        mkdir -p perf/recordings
        OUT="perf/recordings/sp-$(date +%Y%m%d-%H%M%S)${TAG:+-$TAG}.jfr"
        jc JFR.dump name=ce filename="$DIR/$OUT" ${AGE:+maxage=$AGE}
        if [ ! -s "$OUT" ]; then
            echo "Dump failed (see above). Is it recording? Run: tools/perf/sp.sh start"
            exit 1
        fi
        echo "Saved $(du -h "$OUT" | cut -f1) to $OUT"
        report "$OUT"
        ;;
    stop)
        jc JFR.stop name=ce
        ;;
    deep)
        # A second recording that only enables the deep-level pack events; JFR records the union of the running
        # recordings' settings, so the main recording's dump holds them for the window (feature_writeup/perf.md 3.8).
        if [ "$1" = off ]; then
            jc JFR.stop name=ce-deep
            exit
        fi
        SECS=${1:-60}
        if ! jc JFR.check name=ce 2>/dev/null | grep -q 'name=ce'; then
            echo "Not recording yet: run tools/perf/sp.sh start (or wait) first, so the deep window lands in a dump."
            exit 1
        fi
        jc JFR.stop name=ce-deep > /dev/null 2>&1
        jc JFR.start name=ce-deep settings="$DIR/server/perf/ce-deep.jfc" duration="${SECS}s" > /dev/null &&
            echo "Deep level on for ${SECS} s (the hooks switch within a second). Then: tools/perf/sp.sh dump"
        ;;
    *)
        sed -n '2,13p' "$0"
        exit 1
        ;;
esac
