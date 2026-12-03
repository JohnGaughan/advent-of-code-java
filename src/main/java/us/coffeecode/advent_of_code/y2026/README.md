# Year 2026: Christmas Train

## Day 1: Dusty Shed

[Year 2026, day 1][1.0]

The first day is a simple one as usual.

Read in a list of integer values and count how many times each value exists in the input. Create a grouping of the value to its
count, sort by the count, then multiply the identifiers for the top three values - not their counts.

Parts one and two differ only by the sort order. Part one sorts greatest count to least count. Part two reverses that.

My implementation uses the same algorithm for both parts, requiring a comparator to specify the part-specific ordering.

## Day 2: Fulminating Farmland

[Year 2026, day 2][2.0]

The second day is an exercise in reading a string and decoding its instructions regarding where to move in one dimension. At
first the repetition between the input at the waypoints was a little confusing, but the important thing is the waypoints are
static and repeating.

The repetition immediately made me think of modulo arithmetic, although I found it simpler not to use it. Regardless, the idea is
similar.

Instead of an infinitely repeating sequence of waypoints, treat the state as a circle with only six waypoints. The `r` position
is waypoint zero, and each subsequent waypoint maps to a number up to five.

When reading the input, map the instructions from the color abbreviation into a number from zero to five.

Tracking the current location and total distance traveled, look at each instruction. Move to that location and determine how many
steps it adds: since we are doing fake modulo arithmetic we add the difference between the new location and current location. If
that is a negative number, add the total number of steps in the circle to bring it back positive.

This ends up being extremely fast and efficient.

For part two we need to maximize the total number of steps. The problem statement explains what to do but not really _why_.

At any point the maximum number of locations to move in the current program iteration will always be to loop around back to the
current step: this has the maximum move length. The next best option is the location immediately behind us, and so on until the
worst option is the one immediately in front of us.

The easy way to achieve this is to sort the input using a custom sort algorithm that puts `r` first, then reverses the remainder
of the input options. The sort order then becomes `rvbgyo`. This is a custom step in input processing: the movement algorithm is
identical.

## Day 3: Foggy Forest

[Year 2026, day 3][3.0]

Day three is all about finding squares in a grid. By now this is a familiar endeavor. Read the input into a 2D boolean array and
look for patterns.

Both parts scan the input looking for the top-left corner or anchor for the square. For each such occurrence, find candidates for
the next corner. If found, calculate where the other two corners should be. If they are present, increment the counter that
tracks all occurrences.

For part one the scan for the second corner is simple: check to the right along the current row. For each potential corner get
its distance from the first corner and use that to construct where the two bottom corners will be. Check those next, and be sure
to perform bounds checking as well.

Part two allows rotating the squares so the sides are not nicely aligned along grid lines. The algorithm is similar, with the
first change being to check a whole rectangle of possibilities for the second corner. To avoid double-counting squares, we assume
they are rotated zero or more degrees clockwise but less than ninety degrees. This entails searching a rectangle starting one
unit to the right of the first corner and in the same row or lower.

For each candidate, find the difference for both X and Y coordinates from the first. Combine these deltas with the first two sets
of coordinates but due to rotational symmetry we actually combine the X deltas with Y coordinates and vice versa.

Perform the same bounds checking and see if those coordinates are true (have trees) just like in the first part.

I am not happy with the nested loops but it runs extremely quickly. I may refactor this into something a bit easier to read.

[1.0]: https://adventofcode.com/2026/day/1
[2.0]: https://adventofcode.com/2026/day/2
[3.0]: https://adventofcode.com/2026/day/3
