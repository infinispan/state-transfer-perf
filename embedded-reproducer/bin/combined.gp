# Combined chart: full node lifecycle (CPU usage) stacked above the throughput
# window, sharing one time axis and one set of phase bands (startup,
# population, warmup, test, state-transfer).
#
# Usage: gnuplot -c combined.gp "mpstat.dat" "throughput.csv" "<csv_offset>" "phases.gp" "<xmax>" ["output.png"]
#
# - mpstat.dat  : elapsed-seconds CPU samples (same format bin/plot already
#                 produces for cpu-usage.png), spanning the full process life.
# - throughput.csv : reads.csv or writes.csv, whose own Time column starts at
#                 0 when the workload phase begins.
# - csv_offset  : seconds to add to the CSV's Time column to place it on the
#                 same axis as mpstat.dat (see bin/plot's node.out parsing).
# - phases.gp   : gnuplot `set object`/`set label` statements for the
#                 pre-workload phases, generated from node.out. Must not use
#                 object/label ids >= 5 -- this script reserves id 5 for the
#                 state-transfer band it detects from the CSV itself.
# - xmax        : full lifecycle duration (seconds), used as the shared xrange.

if (!exists("ARG1") || !exists("ARG2") || !exists("ARG3") || !exists("ARG4") || !exists("ARG5")) {
    print "Usage: gnuplot -c combined.gp <mpstat.dat> <throughput.csv> <csv_offset> <phases.gp> <xmax> [<output.png>]"
    exit
}

mpstat_file = ARG1
csv_file    = ARG2
csv_offset  = ARG3 + 0.0
phases_file = ARG4
xmax        = ARG5 + 0.0

if (exists("ARG6")) { outputfile = ARG6 } else { outputfile = 'combined_chart.png' }

set terminal pngcairo size 3840,2800 enhanced font 'Verdana,20'
set output outputfile

load phases_file

# Detect the state-transfer window from the CSV's own phase column, shifted
# onto the shared lifecycle axis.
set datafile separator ","
set datafile columnheaders
transfer_start = -1
transfer_end = -1
track_transfer(t, phase) = (phase eq "transfer" ? \
    (transfer_start < 0 ? transfer_start = t + csv_offset : 0, transfer_end = t + csv_offset, 1) : 0)
stats csv_file using (track_transfer($1, strcol(2))) nooutput

if (transfer_start >= 0) {
    transfer_duration = transfer_end - transfer_start
    set object 5 rectangle from transfer_start, graph 0 to transfer_end, graph 1 \
        fillcolor rgb "#FFE0E0" fillstyle solid 0.4 noborder behind
    set label 5 sprintf("state transfer (%.1fs)", transfer_duration) at (transfer_start + transfer_end) / 2.0, graph 0.95 \
        center font ",18" tc rgb "#CC0000"
}

stats csv_file nooutput
num_cols = STATS_columns

set multiplot layout 2,1 margins 0.06,0.95,0.08,0.9 spacing 0,0.12

# The two panels' automatic "outside top" keys collide in multiplot mode
# (gnuplot doesn't scope them per-pane), so each key is pinned to an explicit
# screen position instead: one above the CPU pane, one in the row gap above
# the throughput pane, matching the margins/spacing set above.

# --- Top panel: CPU usage across the full lifecycle ---
set datafile separator whitespace
set xrange [0:xmax]
unset xlabel
set ylabel "CPU %"
set yrange [0:100]
set grid ytics
set style fill solid 0.6 noborder
set key at screen 0.5, 0.97 center horizontal

plot mpstat_file using 1:($2+$3+$4+$5) with filledcurves x1 title "%iowait+sirq" lc rgb "#e6a820", \
     "" using 1:($2+$3) with filledcurves x1 title "%sys" lc rgb "#cc4444", \
     "" using 1:2 with filledcurves x1 title "%usr" lc rgb "#4477aa"

# --- Bottom panel: per-node throughput, only populated during the workload window ---
set datafile separator ","
set datafile columnheaders
set xrange [0:xmax]
set xlabel "Time (seconds)"
set ylabel "Throughput (Operations/sec)"
set autoscale y
set grid ytics
set key at screen 0.5, 0.475 center horizontal

plot_cmd = "plot csv_file using (\$1+csv_offset):3 with lines lw 2 title columnhead(3)"
do for [i=4:num_cols] {
    plot_cmd = plot_cmd . ", '' using (\$1+csv_offset):" . i . " with lines lw 2 title columnhead(" . i . ")"
}
eval(plot_cmd)

unset multiplot
unset output
print "Chart generated: " . outputfile
