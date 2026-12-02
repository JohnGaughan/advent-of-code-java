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
import java.util.function.IntUnaryOperator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 2)
@Component
public class Year2026Day02 {

  /** Used to convert input code points to index values in the string. */
  private static final String MAPPING = "roygbv";

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    return calculate(pc);
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return calculate(pc);
  }

  private long calculate(final PuzzleContext pc) {
    int location = 0;
    long distance = 0;
    for (int i : load(pc)) {
      if (i <= location) {
        distance += MAPPING.length();
      }
      distance += (i - location);
      location = i;
    }
    return distance;
  }

  private int[] load(final PuzzleContext pc) {
    int[] input = Arrays.stream(il.fileAsCodePoints(pc))
                        .map(i -> MAPPING.indexOf(i))
                        .toArray();
    if (pc.getBoolean("sort")) {
      // Sorting looks weird but this is the simplest way to do the custom sort with IntStream.
      input = Arrays.stream(input)
                    .map(MAPPER)
                    .sorted()
                    .map(MAPPER)
                    .toArray();
    }
    return input;
  }

  private static final IntUnaryOperator MAPPER = (i -> i == 0 ? 0 : MAPPING.length() - i);
}
