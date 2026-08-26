# Per-step scaling chart for --one-at-time runs: clustered bars comparing the
# coordinator's own rehash time against the joining member's own init time at
# each step, plus the cumulative time to scale from the first to each step.
#
# Usage: gnuplot -c scale-steps.gp "scale-steps.csv" ["output.png"]
#
# scale-steps.csv columns (see ControlHandler.writeScaleStepsToFile):
#   Step,FromSize,ToSize,StartSeconds,EndSeconds,DurationSeconds,
#   CoordinatorRehashSeconds,JoinerAddress,JoinerInitSeconds,LostSegments

if (!exists("ARG1")) {
    print "Error: No data file specified."
    print "Usage: gnuplot -c scale-steps.gp \"<scale-steps.csv>\" \"[<output.png>]\""
    exit
}
datafile = ARG1

if (exists("ARG2")) { outputfile = ARG2 } else { outputfile = 'scale_steps_chart.png' }

set terminal pngcairo size 3840,2400 enhanced font 'Verdana,20'
set output outputfile

set datafile separator ","
set datafile columnheaders

set multiplot layout 2,1 margins 0.07,0.97,0.08,0.9 spacing 0,0.14

# --- Top panel: per-step duration, coordinator rehash vs. joiner init ---
# Both numbers come from the same scale() call but measure different things:
# how long the coordinator's own view took to finish rehashing, vs. how long
# the newly joining member took to start its own cache manager and join.
set style data histograms
set style histogram clustered gap 1
set boxwidth 0.8
set style fill solid 0.8 border -1
set grid ytics
set yrange [0:*]
set ylabel "Duration (s)"
set xlabel "Cluster size (after step)"
set key at screen 0.5, 0.97 center horizontal

plot datafile using 7:xtic(3) title "Coordinator rehash" lc rgb "#4477aa", \
     '' using 9 title "Joiner init" lc rgb "#cc4444"

# --- Bottom panel: per-step timeline, one shaded band per scale step ---
# Band width and the total both use CoordinatorRehashSeconds, not the raw
# wall-clock DurationSeconds (StartSeconds/EndSeconds) -- DurationSeconds
# includes broadcast + waiting on the joiner's own cache-manager startup
# (JoinerInitSeconds), which is largely unrelated to how long the actual
# rehash/state-transfer took. The axis is therefore a cumulative-rehash-time
# timeline, not real elapsed wall-clock time; bands are chained back-to-back
# from that sum so a band's width always matches its labeled duration.
stats datafile using 4 nooutput
nrows = STATS_records

stats datafile every ::0::0 using 2 nooutput
firstFromSize = STATS_min
stats datafile every ::(nrows-1)::(nrows-1) using 3 nooutput
lastToSize = STATS_min

cum = 0
do for [i=0:nrows-1] {
    stats datafile every ::i::i using 2 nooutput; fromSz = STATS_min
    stats datafile every ::i::i using 3 nooutput; toSz = STATS_min
    stats datafile every ::i::i using 7 nooutput; rehash = STATS_min
    stats datafile every ::i::i using 10 nooutput; segs = STATS_min

    s = cum
    e = cum + rehash
    cum = e

    labelY = (i % 2 == 0) ? 0.65 : 0.35

    set object (i+1) rectangle from s, graph 0 to e, graph 1 \
        fillcolor rgb "#FFE0E0" fillstyle solid 0.5 border lc rgb "#CC0000"
    set label (i+1) sprintf("%d -> %d (%d segments)\n%.2fs", fromSz, toSz, segs, rehash) at (s+e)/2.0, graph labelY \
        center font ",16" tc rgb "#CC0000"
}
xmax = cum

unset ytics
set yrange [0:1]
set xrange [0:xmax]
set ylabel ""
set xlabel "Cumulative coordinator rehash time (s)"
set title sprintf("Total %d -> %d: %.2fs", firstFromSize, lastToSize, xmax) font ",22" tc rgb "#333333"

plot NaN notitle

unset multiplot
unset output
print "Chart generated: " . outputfile
