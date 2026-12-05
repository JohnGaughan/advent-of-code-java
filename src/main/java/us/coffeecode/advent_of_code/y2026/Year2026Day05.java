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

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 5)
@Component
public class Year2026Day05 {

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

  /** Base case that starts the recursive algorithm. */
  private long calculate(final PuzzleContext pc) {
    final List<String> buttons = il.fileAsObjectsFromSplit(pc, SPLIT, s -> s.substring(1, s.length() - 1));
    final Set<Long> values = new HashSet<>(0x20000);
    calculate(values, buttons, pc.getInt(PARAMETER_DEPTH), 0, new HashSet<>(0x20000));
    return values.stream()
                 .mapToLong(Long::longValue)
                 .sum();
  }

  /** Recursive case that calculates one button presses at one step of recursion. */
  private void calculate(final Set<Long> values, final List<String> buttons, final int depth, final long value, final Set<CacheKey> cache) {
    final CacheKey key = new CacheKey(depth, value);
    if (!cache.contains(key)) {
      cache.add(key);
      for (int i = 0; i < buttons.size(); ++i) {
        final long newValue = apply(value, buttons.get(i));
        if (newValue != value) {
          values.add(Long.valueOf(newValue));
          if (depth > 1) {
            calculate(values, buttons, depth - 1, newValue, cache);
          }
        }
      }
    }
  }

  /** Apply a button press to an input value. */
  private long apply(final long value, final String button) {
    if (button.length() == 1) {
      final long newValue = value * 10 + Long.parseLong(button);
      return newValue > MAX_VALUE ? value : newValue;
    }
    else if (button.startsWith(MULTIPLY)) {
      final long newValue = value * Long.parseLong(button.substring(1));
      return newValue > MAX_VALUE ? value : newValue;
    }
    else if (button.startsWith(DIVIDE)) {
      return value / Long.parseLong(button.substring(1));
    }
    else if (button.contains(REPLACE)) {
      String str = Long.toString(value);
      str = str.replace(button.charAt(0), button.charAt(button.length() - 1));
      return Long.parseLong(str);
    }
    else if (button.equals(OCT)) {
      final String str = Long.toOctalString(value);
      final long newValue = Long.parseLong(str);
      return newValue > MAX_VALUE ? value : newValue;
    }
    else if (button.equals(BKSP)) {
      return value / 10;
    }
    else {
      throw new IllegalStateException("Unrecognized button [" + button + "]");
    }
  }

  /**
   * Object identifying recursive state that has been encountered. Used for memoization to avoid redundant calculations.
   */
  private record CacheKey(int depth, long value) {}

  /** Regular expression used to split the input which is a list of button identifiers. */
  private static final Pattern SPLIT = Pattern.compile("\\s");

  /** Key in parameters.properties controlling how far we are allowed to recurse. For part two, set this high. */
  private static final String PARAMETER_DEPTH = "depth";

  /** Maximum value allowed: if a calculation overflows this number we ignore the calculation. */
  private static final long MAX_VALUE = 9999;

  /** Button prefix identifying the multiplication operator. */
  private static final String MULTIPLY = "*";

  /** Button prefix identifying the division operator. */
  private static final String DIVIDE = "/";

  /** Button prefix identifying the digit replacement operator. */
  private static final String REPLACE = "->";

  /** Button prefix identifying the operator for converting to octal and back to decimal. */
  private static final String OCT = "oct";

  /** Button prefix identifying the backspace operator, or "division by ten." */
  private static final String BKSP = "bksp";
}
