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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 3)
@Component
public class Year2026Day03 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    final boolean[][] grid = il.linesAs2dBooleanArray(pc, '#');
    long squares = 0;
    // Outer loops: find each upper-left anchor point.
    for (int y0 = 0; y0 < grid.length - 1; ++y0) {
      for (int x0 = 0; x0 < grid[y0].length - 1; ++x0) {
        if (grid[y0][x0]) {
          // Look right and check each upper-right corner.
          for (int x1 = x0 + 1; x1 < grid[y0].length; ++x1) {
            if (grid[y0][x1]) {
              // Check the other two corners
              final int y1 = y0 + (x1 - x0);
              if ((y1 < grid.length) && grid[y1][x0] && grid[y1][x1]) {
                ++squares;
              }
            }
          }
        }
      }
    }
    return squares;
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    final boolean[][] grid = il.linesAs2dBooleanArray(pc, '#');
    long squares = 0;
    // Outer loops: find each upper-left anchor point.
    for (int y0 = 0; y0 < grid.length - 1; ++y0) {
      for (int x0 = 0; x0 < grid[y0].length - 1; ++x0) {
        if (grid[y0][x0]) {
          // Next search the entire rectangle that is right of the first corner and equal to or below it.
          for (int y1 = y0; y1 < grid.length; ++y1) {
            for (int x1 = x0 + 1; x1 < grid[y1].length; ++x1) {
              if (grid[y1][x1]) {
                // Calculate where the other corners should be.
                final int dx = x1 - x0;
                final int dy = y1 - y0;
                final int x2 = x0 - dy;
                final int y2 = y0 + dx;
                final int x3 = x1 - dy;
                final int y3 = y1 + dx;

                // Check the other two corners.
                if ((x2 >= 0) && (x2 < grid[0].length) && (y2 >= 0) && (y2 < grid.length) && (x3 >= 0) && (x3 < grid[0].length)
                  && (y3 >= 0) && (y3 < grid.length) && grid[y2][x2] && grid[y3][x3]) {
                  ++squares;
                }
              }
            }
          }
        }
      }
    }
    return squares;
  }

}
