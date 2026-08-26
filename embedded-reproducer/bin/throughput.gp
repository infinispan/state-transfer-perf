# Generic Gnuplot script to plot node throughput as a multi-line graph
# with optional transfer window shading.
#
# Usage: gnuplot -c throughput.gp "input.csv" ["output.png"]

# --- Argument Handling ---
# Check for the input file argument.
if (!exists("ARG1")) {
    print "Error: No data file specified."
    print "Usage: gnuplot -c throughput.gp \"<input.csv>\" \"[<output.png>]\""
    exit
}
datafile = ARG1

# Check for the optional output file argument.
if (exists("ARG2")) {
    outputfile = ARG2
} else {
    outputfile = 'throughput_multiline_chart.png'
}


# --- Output Configuration ---
# Set the output format and file name from variables.
set terminal pngcairo size 3840,2160 enhanced font 'Verdana,20'
set output outputfile

# --- General Plot Styling ---
set title "Node Throughput Over Time (Individual)"
set xlabel "Time (seconds)"
set ylabel "Throughput (Operations/sec)"
set grid
set key outside top center horizontal
set datafile separator ","
set datafile columnheaders
set key box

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
        fillcolor rgb "#FFE0E0" fillstyle solid 0.4 noborder behind
    set label 1 sprintf("state transfer (%.1fs)", transfer_duration) at (transfer_start + transfer_end) / 2.0, graph 0.97 \
        center font ",18" tc rgb "#CC0000"
}

plot_cmd = "plot datafile using 1:3 with lines lw 2 title columnhead(3)"

do for [i=4:num_cols] {
    plot_cmd = plot_cmd . ", '' using 1:" . i . " with lines lw 2 title columnhead(" . i . ")"
}

# --- Execute the Plot Command ---
# Use 'eval' to execute the dynamically generated command string.
eval(plot_cmd)

# Unset the output to finalize the file.
print "Chart generated: " . outputfile
unset output
