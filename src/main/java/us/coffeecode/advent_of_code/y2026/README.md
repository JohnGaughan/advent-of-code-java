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

Scan the grid minus the right column and bottom row looking for trees, or true values. If one is found search for squares that
use that coordinate as a corner. Each part provides a pluggable algorithm to find candidates for the next corner in the clockwise
direction.

Next, iterate all of those candidates. Extrapolate the other two corners and check them. If both are valid, increment a counter
and keep checking for more squares until this "anchor" point is exhausted. Then repeat for the next starting location. The first
two points were already checked so we only need to check the second two.

When finding all of the "next" corners we do some optimization so the algorithm does not waste time looking at locations that
cannot possibly be valid, nor does it return candidates that are not valid in the grid.

The pluggable algorithm takes the grid itself and the first point. Each part is implemented differently.

Part one has the restriction that squares are grid-aligned, meaning their edges are parallel to the grid itself. This simplifies
the search quite a bit. We can look at every point to the right of the first point, and imagine swinging that point down. If it
would be off the bottom of the grid, stop looking. We do this by limiting the search to the right by the number of remaining rows
below the current point. From here it is a simple stream operation to iterate those X coordinates, build points, filter those
that are valid in the grid, and returning a collection.

Part two starts with the same optimization because it also accepts grid-aligned squares. However, it also needs to look down in
addition to right. It is easier to think of this on a column-by-column basis when understanding this optimization. As we look
down a column that will swing the next point down and left, but mostly down; and the fourth point left and up, but mostly left.
We need to limit the search down based on whether those coordinates would actually be in the grid. We do this with two conditions
and using `Math.min()` to find the more restrictive of the two: if either is out of bounds, then toss this candidate out.

The Y limit is to take the X coordinate of the first point and add the difference between the height of the grid and the current
X coordinate. The second Y limit is to add both X and Y coordinates of the first point and add one.

As we move left to right in the grid the first limit effective prevents squares where the fourth corner would be out of bounds
off the left or bottom edges of the grid: moving further away to the right of the first point reduces how far down the grid we
look. Think of it like trying to wiggle a larger and larger square: it has less room to move, so we do not need to search as low
in the grid the further right we move that second corner.

The second limit is strictly about the left edge and does not vary based on the position of the second candidate point: there is
a hard limit to how low we look which is the sum of the first points's coordinates. If we look any lower than this limit then a
square would swing out of bounds to the left.

There is some overlap in what these two limits enforce, but together we ensure that the first two points that define one edge of
the square will be completely in-bounds. Later on when actually checking the other corners we do not even need to bother checking
they are in-bounds because the up-front math already did that.

## Day 4: Perilous Pier

[Year 2026, day 4][4.0]

At first, this looks a bit tough: find a string that, when repeated, matches the input string where the `?` character is a
wildcard. Maybe some sort of regular expression?

It turns out to be a bit simpler than that. Probe the string starting with a size of one and working up to the entire string
length. Create a probe of that size containing all `?`. Chop the input string into pieces of the same size. Compare the probe to
each piece in turn by trying to match the two strings. If the probe has a `?` in a particular position, copy the value from the
string. Otherwise, see if the value in the probe matches the string piece: if it is the same or the string piece contains `?` in
that location, then it matches. Keep going. If there is a mismatch then abandon this chunk size and try one size larger.

Eventually it will either match or the probe will be the size of the entire input string, giving us the size.

For part one each line is a separate string so add up all the probe lengths. For part two we treat the entire file as one string
after filtering out newlines. It is the same algorithm but with different input processing.

It turns out to be a fairly simple solution that runs quickly. 

## Day 5: Rhythmic Factory

[Year 2026, day 5][5.0]

This puzzle starts out looking like a calculator but is actually an exercise in recursion with some arbitrary limitations.
Specifically, we do not limit recursion based on depth but rather the value calculated. While part one can easily be implemented
using nested loops I opted for using the same implementation for both and limiting recursion depth. While the depth is a
parameter stored in a separate repository, I set it to sixteen for part two which was plenty high enough.

The key here like with most recursive puzzles is to use memoization. If we encountered the same number at the same depth of
recursion previously then there is no need to continue down that branch of the search tree because it is redundant. I am not sure
why we need to know the depth of recursion as it should not matter for part two, but not including it produces incorrect answers.
It appears that not factoring in recursion depth omits around half of the solutions.

At each step of recursion we try all of the buttons one after another. If the number did not change then that is the stop
condition and we abandon that branch. Part one never triggers that condition so it is safe to reuse it. Otherwise, we save that
number as having been seen and continue recursion if there is more depth remaining in the search tree.

When processing is complete we simply add up all of the numbers encountered in the search which is the answer. 

## Day 6: Obscured Airfield

[Year 2026, day 6][6.0]

We are given a directed graph. Based on the problem description the graph is basically a big square laid out like a sheet of
graph paper where nodes are line intersections and edges are the lines. We can safely assume the square's size is an odd number
of nodes given the requirement in part one.

There are several ways to solve part one, and the code in this repository is not my first solution. I had to refactor it for part
two and while I could have kept it I prefer the brevity of reusing the same parsing logic.

First step is to load the input data and build a mapping of each node to its neighbor nodes. I build this with links in both
directions which is not how the input is supplied, because this makes the next step easier.

Once we have the graph loaded we can allocated a two-dimensional array to hold the square. Because it is a square, we can take
the square root of the count of nodes in the graph to get the side length.

Next we start by finding one corner to anchor the remainder of the input loading algorithm. Find any node with two neighbors. It
does not matter which one. Set that at coordinate `(0, 0)`. Next, iterate to the right. At each grid location look left. Pick any
of its neighbors with fewer than four of its own neighbors that has not already been added. Nodes on the boundary of the square
are guaranteed to have either two or three neighbors.

Now that we have the top row populated we can iteratively populate the remainder of the grid easily. Moving downward, look at the
node above. Find its one neighbor that has not already been added. That is the current node.

For part one we simply find the center node's ID. Symmetry is irrelevant: no matter what orientation the grid was loaded in, the
center will always be the same.

Part two was a bit more work, but it reminded me of [Year 2020, Day 20: Jurassic Jigsaw][6.1]. That puzzle was literally a
puzzle: we needed to take a bunch of jumbled up pieces of a bigger image and perform various transformations on them until they
fit together into a much larger image, then perform additional analysis on it.

Transforming the grid itself would be tedious and messy, and continuously copy irrelevant data since we only care about four
nodes in the graph. Instead, the algorithm loads the constraints which are simply the node IDs we use to orient the grid as well
as their desired coordinates. Three non-colinear points define a plane in geometry, but the same three define the transformations
in this context.

We then locate the three nodes in the grid.

The goal for the next part is to identify the pattern, or relative positioning, of the three given points. If we find the same
pattern then we can do math to get the answer for the fourth node.

Next we iterate through twelve transformations in two groups. Rotation can be any of 0°, 90°, 180°, or 270°. Flipping or
mirroring can be any of none, X-direction, or Y-direction. Flipping in both is equivalent to rotation by 180° so we ignore that.

For each transformation we apply it to the locations we looked up earlier. We get the difference between the constraint's desired
coordinates and its corresponding node's actual coordinates. If the three offsets are identical then we found the correct
transformation. Apply that transformation to the target node's actual location, then add the offset we just found.

Convert the resulting point object into a string and that is the answer.

This algorithm is quite efficient, running in under 10ms on my hardware. Typically these graph problems have some sort of
deliberate performance speed bump that requires optimization to overcome, such as memoization or simply ignoring entire branches
of the search tree. Thankfully this graph is a basic grid and we don't need to do any traditional graph traversals.

## Day 7: Lava Flows

[Year 2026, day 7][7.0]

We start the second half of Advent of Code 2026 with a linear algebra problem, although that is not obvious until part two.

We are given around 900 instructions in one of three forms:

* A is at x,y
* A is x,y from B
* A is between B and C

Where the final type means A is at the _midpoint_ of the line segment `BC`. More precisely, its X and Y coordinates are each the
average of B's and C's.

There appear to be two disjoint sets of locations in the file. Part one has us search for the location `SHOVEL` which is trivial
to do using basic searching as we encounter locations. The rule for `SHOVEL` references other locations which reference others
and so on. If we visualize this as a tree structure with `SHOVEL` at the top, then all of the leaf nodes have rules of the first
form which are easy to resolve.

Part two is a lot trickier. At first it might appear that we need to find an `X` pattern in the output if we print the locations
to an image, but no, we need to find the location identified by `X`. However, it is not actually defined anywhere in the input:
it is only ever referenced on the right-hand side of a rule. Furthermore, the left-hand of the rules, `A` above, are not unique:
a single location may have several rules that define it. That means we cannot simply load input rules into a hash map and use the
left-hand location (`A`) as the key.

Furthermore, there are _many_ examples of variables never being defined anywhere. This is not as simple as inverting a single
rule and coming up with our own rule to make a simple "part one" solution work. This is far more complicated than that.

Instead, we need to consider each rule as a pair of equations, one each for X and Y:

* Ax = x and Ay = y
* Ax = Bx + x and Ay = By + y
* 2Ax = Bx + Cx and 2Ay = By + Cy

There will be locations that have multiple definitions. Transitively, we can eliminate them. If `A = B` and `B = C`, then `A = C`
and we can forget about B. There are other cases where locations are the same, but with different identifiers. For example:

* A is at 10,10
* B is 2,2 from A 
* C is 2,2 from A 

This means that `B = C`.

Locations may also not be fixed points, they may be truly variable. There are better explanations than I can give, but some
systems of equations are set up such that some of the variables do not matter as far as their actual location goes. All that
matters is that other equations reference them and that transitive dependency will define locations that actually matter for
finding the answer to the puzzle.

This is all rather complex and there are several ways to solve this. My linear algebra is a bit weak compared to other math I am
actually good at, so I opted for plugging these equations into [Z3][7.1] and letting that library find the answer. This is what I
did for [Year 2025 Day 10: Factory][7.2] as well so I was already familiar with it.

The only issue I found is that while coordinates are all given as integers and the answer has integer coordinates, it appears
that intermediate values are rational instead of integers. This may be due to the `between` instructions dividing by two to get
an average of two values, but Z3 may be doing other stuff under the hood that I cannot see. Regardless, I had to use
[real math][7.3] instead of [integer math][7.4] to get the correct answer.

Finally, the Z3 solution works for both parts. I scrapped the naive implementation I wrote for part one and use the same solver
for both.

## Day 8: Word Pass

[Year 2026, day 8][8.0]

We are given an algorithm to take a string and expand it to arbitrary length using well-defined rules. We then need to read
characters from that string. Part one was easy enough to brute force but if you have been doing Advent of Code for any length of
time then you know what is coming in part two.

Given a location deep in the output string it is infeasible to generate the text and look it up directly. Instead, we need to
work backwards and find where each character we need to read from the output was copied from. Then do this again and again until
we have an index in the original seed string.

My implementation does this in a loop in a function that takes a string index. While the index is greater than the greatest index
in the string we loop to reduce it.

First, given an index out of bounds of the original string, we need to know its ordinal in terms of characters added. For
example: given a seed string of length five, index eight was the third character added.

Next, the key insight is that characters are added in groups for each step of the puzzle's algorithm where the count of
characters added increments in a set pattern: the [triangular numbers][8.1]. This sequence is a staple of basic number theory and
has previously shown up a few times in Advent of Code.

If we take the triangular number formula `T(n) = n(n+1)/2` and solve for `n` with integer coefficients we get
`0 = n^2 + n - 2T(n)`. This is a quadratic in terms of the input to the triangle function which is what we need for the next
part of the solution. We cannot factor this in the general case because `T(n)` is itself a variable that changes at each step of
the algorithm. So we apply the quadratic formula and take the positive branch: the negative branch is guaranteed to provide a
negative answer which is not useful for solving the problem.

We are left with `n = (sqrt(1 + 8T(n)) - 1)/2` after simplifying. However, there is a subtle issue here: we are dealing with
integers which creates an off-by-one edge case.

Consider T(4) = 10. If we have the index 10, the discriminant is a perfect square, 81, and the formula gives us 4 back. If we
instead plug in 9 we also want to get back 4 because that was added in the same step: however, the integer square root rounds
down as does division by 2 and we instead get back 3. The code makes some slight adjustments to account for this such that every
index added in step `n` returns `n` from this calculation.

We now have three numbers using which we can find the previous index from which the current character would have been copied had
we actually been copying numbers:

* The number `n` which is the step number of the algorithm. This doubles as the source index from which characters would have
  been copied.

* The value `T(n)` which is the total number of characters copied by that step. This double as the index of the final character
  copied in step `n`.

* The current index `x` between the first and last characters copied.

Since characters are reversed when copied we then get the distance from `x` to `T(n)`. We reflect this back to the start of the
added characters, or `n`. Add in the seed length to get the "real" index and we have a new index and go back to the top of the
loop to keep going until it breaks.

One thing that is slightly confusing here is mixing the index into the full virtual string with the index of what was added after
the seed. The second index, `x` in the code, is used for calculations with the triangle number. When we get the offset value it
cancels out because it is both added and subtracted, although that is hidden behind local variables. This is why the offset value
used to set a new string position lines up correctly.

This algorithm runs extremely quickly. The string position reduces at each step starting out very rapidly then slowing down near
the end. The loop iterates three or four times for each character in part one but only six or seven times in part two. Increasing
the string index by a massive amount only doubles the number of iterations. At first glance it is tempting to say it runs in
`O(log(n))` time but this is not the case: it is actually `O(sqrt(n))`. This is because it is undoing a quadratic and uses the
integer square root function, but there is another indicator which is for smaller inputs it runs worse than in logarithmic time.

Either way, it runs in a trivial amount of time given the input was clearly designed to fit inside a 64-bit signed integer
considering the multiplication by 8 (bitshift left by 3) which _barely_ fits. Making this string any larger would require
`BigInteger`.

## Day 9: Peaceful Parlor

[Year 2026, day 9][9.0]

This puzzle is about constructing a route through a grid such that it forms one big loop. It appears simple enough at first but
there are plenty of opportunities for mistakes when writing a solution.

Performance turned out to be a big issue here so I ended up with a fairly optimized solution that relies on bitwise operations.

Each element in the grid has two integer attributes:

* Direction is an integer where four bits represent each of the four cardinal directions. This stores the directions that a
  particular location can use for connecting to neighbors.

* Color is used to track which locations are connected. Part two's implementation adds this attribute to check for transitive
  connections: more on this below.

Loading the input actually does some of the work. We load the input file into an array and use that to initialize a 2D array of
location objects. Based on the characters in the input and their locations we can immediately turn off some potential connections
or directions. Locations on the edge, for example, cannot connect off the edge. Obstructions have no connections. Given circuit
traces tell us that a location has only two connections. Damaged locations have all four connections.

Part one performs the simple context-based pruning. Iterate over the locations and see which ones have impossible connections:
primarily, this is if a location has connections to two solved locations then we can remove its connections to any other
neighbors. Being "solved" simply means a location has exactly two directions defined.

Repeat this until the algorithm does not modify anything and we have the answer to part one.

For part two we need more. It runs a coloring algorithm that starts out running the first algorithm then coloring the entire
grid such that locations that are solved and connected to each other all have the same color. Then we iterate through the grid
and check adjacent neighbors that are both unsolved, meaning more than two directions still defined.

For each pair, check their defined directions that do not point to each other. For each direction see if the target location has
a color: if so, collect it. Then check the colors against each other: if there are any in common, sever the connection between
these two locations and keep going.

If this makes any changes then start over: run the part one algorithm now that we made changes that it cannot make, recolor the
grid, and repeat until there are no more changes. Then score the grid.

I am not sure if this works because the input is carefully constructed to make it work or if it is some property of there needing
to be a single loop. I feel like it is probably the latter, similar to a Sudoku that is missing most of its numbers but still has
a single solution. There are enough rules in place to make this work that we necessarily run into certain types of bottlenecks
that this algorithm can solve.

Other solutions I came up with worked but were extremely slow: this runs in under 90ms for part two.

## Day 10: Icy Expanse

[Year 2026, day 10][10.0]

Today is a maze puzzle with a predictable twist.

Input parsing turns the file into a list of list of puzzles which works for both parts. A maze consists of a start, an end, and a
map where the keys are all the valid locations and the values are the distances from the goal. The input parsing runs a recursive
method that works backward from the end to get the distance to it from each location.

Part one simply looks up the answer directly because the cost for the start was already calculated.

Part two uses the A\* search algorithm in parallel between all of the mazes in a group at the same time. The heuristic is a
combination of the greatest distance to the end at each step plus the number of steps. The reason is for two states with equal
positions we want to bury the one that took more steps to get there.

This is slow, but it works.

## Day 11: Sprawling Warehouse

[Year 2026, day 11][11.0]

Part one is fairly straightforward. Parse the instructions into a data structure and execute them. This returns a single value
which is the answer.

Part two is trickier, of course. We start with a value and run the calculations in reverse. This is easy for regular calculations
but creates multiple answers with conditional expressions. Consider the following simple program:

1. acc = acc + 2 if acc < 2026

Two values produce the desired result of 2026:

* 2024 is less than 2026, so we add two to get the 2026 that we start with (remember this is reversed).
* 2026 itself works because it fails the conditional check and remains unchanged.

The program instructions are careful crafted to create these splits when running in reverse and generate an enormous amount of
program inputs. My answer was in the order of magnitude of hundreds of trillions, or around 46-50 bits. Tracking this using a set
or anything else that tracks them individually is simply not feasible. The numbers also will not fit in a 32 bit integer so we
must use 64 bit long integers.

I opted for using range objects to track the start and end of consecutive values that work. The range class I wrote handles some
of the low-level work such as merging and sorting ranges to keep the quantity of range objects reasonable.

The program logic is fairly simple. Start with a range of (2026, 2026) where ranges are inclusive at both ends and each step
operates on a sorted list of ranges. For each instruction simply reverse it. If it is not conditional then we are done: add it to
the results. If it is conditional then apply conditional logic below and put all of the results in the new list. Sort and merge
the list of ranges and process the new instruction using the new ranges.

Conditional logic is fairly straightforward and simple but getting there hurt my brain a bit. We branch based on whether the
conditional is less-than or greater-than but the logic is equivalent, just reversed. Consider less-than.

We need to know what part of the newly-calculated range is valid for the condition, so get the intersection of the new range with
all long values from the minimum value to one less than the conditional number. This represents the part of the range that passed
the range check and was calculated. Then we need to find all numbers that failed the range check and passed through unchanged:
this is the intersection of the old range and all values equal to or greater than the conditional value. If either intersection
exists, add it to the list of result ranges.

This runs extremely fast despite the combined output ranges representing a huge amount of integers.

## Day 12: Unfathomable Workshop

[Year 2026, day 12][12.0]

[1.0]: https://adventofcode.com/2026/day/1
[2.0]: https://adventofcode.com/2026/day/2
[3.0]: https://adventofcode.com/2026/day/3
[4.0]: https://adventofcode.com/2026/day/4
[5.0]: https://adventofcode.com/2026/day/5
[6.0]: https://adventofcode.com/2026/day/6
[6.1]: https://adventofcode.com/2020/day/20
[7.0]: https://adventofcode.com/2026/day/7
[7.1]: https://github.com/tudo-aqua/z3-turnkey
[7.2]: https://adventofcode.com/2025/day/10
[7.3]: https://en.wikipedia.org/wiki/Real_number
[7.4]: https://en.wikipedia.org/wiki/Integer
[8.0]: https://adventofcode.com/2026/day/8
[8.1]: https://en.wikipedia.org/wiki/Triangular_number
[9.0]: https://adventofcode.com/2026/day/9
[10.0]: https://adventofcode.com/2026/day/10
[11.0]: https://adventofcode.com/2026/day/10
[12.0]: https://adventofcode.com/2026/day/10
