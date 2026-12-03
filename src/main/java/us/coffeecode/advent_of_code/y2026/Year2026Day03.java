/* Advent of Code answers written by John Gaughan
 * Copyright (C) 2026  John Gaughan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package us.coffeecode.advent_of_code.y2026;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 3)
@Component
public class Year2026Day03 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    return calculate(pc, this::rangePartOne);
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return calculate(pc, this::rangePartTwo);
  }

  private long calculate(final PuzzleContext pc, final BiFunction<boolean[][], Point2D, Iterable<Point2D>> s) {
    final boolean[][] grid = il.linesAs2dBooleanArray(pc, '#');
    long squares = 0;
    // Iterate over every location in the grid except the right-most column and bottom-most row.
    for (int y = 0; y < grid.length - 1; ++y) {
      for (int x = 0; x < grid[y].length - 1; ++x) {
        // If there is a tree at this location, see how many squares have it as a corner.
        final Point2D firstCorner = new Point2D(x, y);
        if (firstCorner.get(grid)) {
          // The range is where to look for the next corner in the counter-clockwise direction. There may be multiple
          // locations in this range which have a valid square.
          squares += countSquares(grid, firstCorner, s.apply(grid, firstCorner));
        }
      }
    }
    return squares;
  }

  private long countSquares(final boolean[][] grid, final Point2D p1, final Iterable<Point2D> secondCorners) {
    long squares = 0;
    // Check each candidate second corner in turn.
    for (final Point2D p2 : secondCorners) {
      // Calculate where the other corners should be.
      final int dx = p2.getX() - p1.getX();
      final int dy = p1.getY() - p2.getY();
      final Point2D p3 = p1.add(dy, dx);
      final Point2D p4 = p2.add(dy, dx);

      // Check the other two corners. Bounds checking when finding candidate corners guarantees these points will be
      // in-bounds, and optimizes out a lot of impossible squares in the process.
      if (p3.get(grid) && p4.get(grid)) {
        ++squares;
      }
    }
    return squares;
  }

  private Iterable<Point2D> rangePartOne(final boolean[][] grid, final Point2D p1) {
    // Don't go further right than there are rows below: the square would fall off the bottom of the grid.
    final int xmax = Math.min(grid[0].length, p1.getX() + grid.length - p1.getY());
    return IntStream.range(p1.getX() + 1, xmax)
                    .mapToObj(x -> new Point2D(x, p1.getY()))
                    .filter(p -> p.get(grid))
                    .toList();
  }

  private Iterable<Point2D> rangePartTwo(final boolean[][] grid, final Point2D p1) {
    final List<Point2D> points = new ArrayList<>(400);
    // Use some basic bounds checking to avoid a lot of points that would define squares that are partially out of
    // bounds.
    final int xmax = Math.min(grid[0].length, p1.getX() + grid.length - p1.getY());
    final int ymax = Math.min(p1.getX() + p1.getY() + 1, grid.length);
    for (int x = p1.getX() + 1; x < xmax; ++x) {
      for (int y = p1.getY(); y < Math.min(ymax, p1.getX() + grid.length - x); ++y) {
        final Point2D p2 = new Point2D(x, y);
        if (p2.get(grid)) {
          points.add(p2);
        }
      }
    }
    return points;
  }
}
