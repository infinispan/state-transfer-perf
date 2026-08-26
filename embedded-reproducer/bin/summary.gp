# Multi-run scale-step summary: same layout as scale-steps.gp, but fed an
# aggregated CSV (see bin/summary) instead of a single run -- bars show the
# mean across runs with min/max error bars, and the timeline uses mean
# coordinator-rehash time per step, so run-to-run variability is visible
# rather than hidden behind a single number.
#
# Usage: gnuplot -c summary.gp "scale-steps-summary.csv" ["output.png"]
#
# scale-steps-summary.csv columns (see bin/summary):
#   Step,Label,FromSize,ToSize,Runs,
#   CoordinatorRehashMean,CoordinatorRehashMin,CoordinatorRehashMax,
#   JoinerInitMean,JoinerInitMin,JoinerInitMax,
#   LostSegmentsMean,LostSegmentsMin,LostSegmentsMax

if (!exists("ARG1")) {
    print "Error: No data file specified."
    print "Usage: gnuplot -c summary.gp \"<scale-steps-summary.csv>\" \"[<output.png>]\""
    exit
}
datafile = ARG1

if (exists("ARG2")) { outputfile = ARG2 } else { outputfile = 'scale_steps_summary_chart.png' }

set terminal pngcairo size 3840,2400 enhanced font 'Verdana,20'
set output outputfile

set datafile separator ","
set datafile columnheaders

stats datafile using 1 nooutput
nrows = STATS_records
stats datafile using 5 nooutput
runs = STATS_max

set multiplot layout 2,1 margins 0.07,0.97,0.08,0.9 spacing 0,0.14

# --- Top panel: per-step mean duration, coordinator rehash vs. joiner init,
# with min/max error bars across runs ---
set grid ytics
set yrange [0:*]
set ylabel "Duration (s)"
set xlabel "Cluster size (after step)"
set xrange [0.5:nrows+0.5]
set xtics 1
set boxwidth 0.35
set key at screen 0.5, 0.97 center horizontal

plot datafile using ($0+1-0.22):6:xtic(2) with boxes fc rgb "#4477aa" fs solid 0.8 border -1 title "Coordinator rehash (mean)", \
     '' using ($0+1-0.22):6:7:8 with yerrorbars lc rgb "#223355" lw 2 pt 0 notitle, \
     '' using ($0+1+0.22):9 with boxes fc rgb "#cc4444" fs solid 0.8 border -1 title "Joiner init (mean)", \
     '' using ($0+1+0.22):9:10:11 with yerrorbars lc rgb "#6d1f1f" lw 2 pt 0 notitle

# --- Bottom panel: per-step timeline, one shaded band per scale step ---
# Positions/labels use CoordinatorRehashMean, chained back-to-back exactly as
# in scale-steps.gp (see that file's comment for why it's mean-rehash-based
# and not real wall-clock time). The label also states the min-max range and
# run count so the spread is legible from the chart itself.
stats datafile every ::0::0 using 3 nooutput
firstFromSize = STATS_min
stats datafile every ::(nrows-1)::(nrows-1) using 4 nooutput
lastToSize = STATS_min

cum = 0
do for [i=0:nrows-1] {
    stats datafile every ::i::i using 3 nooutput; fromSz = STATS_min
    stats datafile every ::i::i using 4 nooutput; toSz = STATS_min
    stats datafile every ::i::i using 6 nooutput; rehashMean = STATS_min
    stats datafile every ::i::i using 7 nooutput; rehashMin = STATS_min
    stats datafile every ::i::i using 8 nooutput; rehashMax = STATS_min
    stats datafile every ::i::i using 12 nooutput; segs = STATS_min

    s = cum
    e = cum + rehashMean
    cum = e

    labelY = (i % 2 == 0) ? 0.65 : 0.35

    set object (i+1) rectangle from s, graph 0 to e, graph 1 \
        fillcolor rgb "#FFE0E0" fillstyle solid 0.5 border lc rgb "#CC0000"
    set label (i+1) sprintf("%d -> %d (%.0f segments)\n%.2fs [%.2f-%.2f, n=%d]", \
        fromSz, toSz, segs, rehashMean, rehashMin, rehashMax, runs) at (s+e)/2.0, graph labelY \
        center font ",16" tc rgb "#CC0000"
}
xmax = cum

unset ytics
set yrange [0:1]
set xrange [0:xmax]
set ylabel ""
set xlabel "Cumulative mean coordinator rehash time (s)"
set title sprintf("Total %d -> %d: %.2fs (mean of %d runs)", firstFromSize, lastToSize, xmax, runs) font ",22" tc rgb "#333333"

plot NaN notitle

unset multiplot
unset output
print "Chart generated: " . outputfile
