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

import java.math.BigInteger;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 8)
@Component
public class Year2026Day08 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public String calculatePart1(final PuzzleContext pc) {
    return calculate(pc);
  }

  @Solver(part = 2)
  public String calculatePart2(final PuzzleContext pc) {
    return calculate(pc);
  }

  private String calculate(final PuzzleContext pc) {
    final Input input = getInput(pc);
    final StringBuilder str = new StringBuilder();
    for (long i = input.start; i < input.start + input.length; ++i) {
      str.appendCodePoint(codePointAt(input.seed, i));
    }
    return str.toString();
  }

  private int codePointAt(final String seed, final long i) {
    // If we are looking for a character past the seed itself, undo the calculation that got it to that point. Repeat
    // until we found the original seed character corresponding to the out-of-range index.
    long str_pos = i;
    System.out.println(str_pos);
    while (str_pos >= seed.length()) {
      // Find the current position in terms of where it is in the characters that were added, which means ignore the
      // seed length.
      final long x = str_pos - seed.length() + 1;

      // Find the string expansion step that added the range the current index is in. This is "n" where T(n) is the
      // triangle number function. This uses the positive branch of the quadratic formula when reversing the triangular
      // number formula, and accounts for an off-by-one error at the top edge of the range.
      final long discriminant = (((x - 1) << 3) + 1);
      final long t_n = 1 + ((intsqrt(discriminant) - 1) >> 1);

      // t_n points to the first character added during this step: get the total number of characters added in this and
      // previous steps. This is simply the triangular number for T(n).
      final long n = (t_n * (t_n + 1)) >> 1;

      // Give the end of the range, get the offset from the end because characters were added in reverse.
      final long offset = n - x;

      // Find the character from which the current one was copied. This will be the step number plus the offset
      // calculated above with an off-by-one correction as described earlier.
      str_pos = t_n + offset - 1;
      System.out.println(str_pos);
    }
    System.out.println();
    return seed.codePointAt((int) str_pos);
  }

  /** Calculate the integer square root which is essentially the floor of the square root. */
  private long intsqrt(final long value) {
    // BigInteger has a highly optimized algorithm for anything that fits in a long.
    return BigInteger.valueOf(value)
                     .sqrt()
                     .longValue();
  }

  private Input getInput(final PuzzleContext pc) {
    final List<String> tokens = il.linesAsStrings(pc, SPLIT)
                                  .stream()
                                  .map(l -> l.getLast())
                                  .toList();
    final long adjust = pc.getLong("start_adjustment");
    return new Input(tokens.get(0), adjust - 1 + Long.parseLong(tokens.get(1)), Integer.parseInt(tokens.get(2)));
  }

  private static final Pattern SPLIT = Pattern.compile("\\s");

  private record Input(String seed, long start, int length) {}
}
