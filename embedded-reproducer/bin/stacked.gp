# Generic Gnuplot script to plot node throughput as a stacked area chart
# with optional transfer window shading.
#
# Usage: gnuplot -c stacked.gp "input.csv" ["output.png"]

# --- Argument Handling ---
# Check for the input file argument.
if (!exists("ARG1")) {
    print "Error: No data file specified."
    print "Usage: gnuplot -c stacked.gp \"<input.csv>\" \"[<output.png>]\""
    exit
}
datafile = ARG1

# Check for the optional output file argument.
if (exists("ARG2")) {
    outputfile = ARG2
} else {
    outputfile = 'throughput_chart.png'
}

# --- Output Configuration ---
# Set the output format and file name from variables.
set terminal pngcairo size 3840,2160 enhanced font 'Verdana,20'
set output outputfile

# --- General Plot Styling ---
set title "Node Throughput Over Time"
set xlabel "Time (seconds)"
set ylabel "Throughput (Operations/sec)"
set grid
set key outside top center horizontal
set datafile separator ","
set datafile columnheaders
set style fill solid 0.6 border -1

# Column 1 = Time, column 2 = phase (skip), columns 3+ = node data.
stats datafile nooutput
num_cols = STATS_columns

# Safely detect the transfer window using a helper function
transfer_start = -1
transfer_end = -1
track_transfer(t, phase) = (phase eq "transfer" ? \
    (transfer_start < 0 ? transfer_start = t : 0, transfer_end = t, 1) : 0)

stats datafile using (track_transfer($1, strcol(2))) nooutput

if (transfer_start >= 0) {
    transfer_duration = transfer_end - transfer_start
    set object 1 rectangle from transfer_start, graph 0 to transfer_end, graph 1 \
        fillcolor rgb "#FFE0E0" fillstyle transparent solid 0.4 noborder front
    set label 1 sprintf("state transfer (%.1fs)", transfer_duration) at (transfer_start + transfer_end) / 2.0, graph 0.97 \
        center font ",18" tc rgb "#CC0000"
}

# Fix: Use filledcurves with a lower and upper bound for true stacking
plot_cmd = "plot datafile using 1:3 with filledcurves x1 title columnhead(3)"

sum_prev = "($3)"
sum_curr = "($3)"

do for [i=4:num_cols] {
    sum_prev = sum_curr
    sum_curr = sum_curr . "+column(" . i . ")"
    # Draw the band specifically between the previous sum and the new sum
    plot_cmd = plot_cmd . ", '' using 1:(" . sum_prev . "):(" . sum_curr . ") with filledcurves title columnhead(" . i . ")"
}

# --- Execute the Plot Command ---
# Use 'eval' to execute the dynamically generated command string.
eval(plot_cmd)

# Unset the output to finalize the file.
print "Chart generated: " . outputfile
unset output
