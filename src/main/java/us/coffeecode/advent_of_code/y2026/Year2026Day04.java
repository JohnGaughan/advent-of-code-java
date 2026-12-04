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

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 4)
@Component
public class Year2026Day04 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    return Arrays.stream(il.linesAsCodePoints(pc))
                 .mapToLong(this::calculate)
                 .sum();
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return calculate(Arrays.stream(il.fileAsCodePoints(pc))
                           .filter(i -> !Character.isWhitespace(i))
                           .toArray());
  }

  private long calculate(final int[] line) {
    long result = 0;
    // Try chunk sizes starting at one and working up to the line length.
    outer: for (int i = 1; i <= line.length; ++i) {
      // Build a probe containing the potential instructions.
      final int[] probe = new int[i];
      Arrays.setAll(probe, n -> '?');
      // Iterate over each chunk of the line.
      for (int j = 0; j < line.length; j += i) {
        // Iterate over each element in the probe.
        for (int k = 0; k < i && j + k < line.length; ++k) {
          final int lineElement = line[j + k];
          // Probe is not set here: copy the value from the line.
          if (probe[k] == '?') {
            probe[k] = lineElement;
          }
          // Probe does not match the chunk: abandon this chunk size.
          else if ((probe[k] != lineElement) && (lineElement != '?')) {
            continue outer;
          }
        }
      }
      result += i;
      break;
    }
    return result;
  }
}
