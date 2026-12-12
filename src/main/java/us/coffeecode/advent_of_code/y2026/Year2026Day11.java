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

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 11)
@Component
public class Year2026Day11 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    long acc = 2026;
    for (final Instruction inst : getInstructions(pc)) {
      if ((inst.comp == null) || inst.comp.check(acc)) {
        acc = inst.apply(acc);
      }
    }
    return acc;
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return Long.MIN_VALUE;
  }

  private List<Instruction> getInstructions(final PuzzleContext pc) {
    return il.linesAsObjects(pc, this::makeInstruction, SPLIT);
  }

  private Instruction makeInstruction(final String[] line) {
    Comparison comp = null;
    long addend = 0;
    boolean accNegated = false;
    if ("acc".equals(line[2])) {
      addend = Long.parseLong(line[4]);
      if ("-".equals(line[3])) {
        addend = -addend;
      }
    }
    else {
      addend = Long.parseLong(line[2]);
      if ("-".equals(line[3])) {
        accNegated = true;
      }
    }

    if (line.length > 5) {
      final boolean less = "<".equals(line[7]);
      final long value = Long.parseLong(line[line.length - 1]);
      comp = new Comparison(less, value);
    }

    return new Instruction(addend, accNegated, comp);
  }

  private record Comparison(boolean less, long value) {

    boolean check(final long acc) {
      if (less) {
        return acc < value;
      }
      return acc > value;
    }
  }

  private record Instruction(long addend, boolean accNegated, Comparison comp) {

    long apply(final long acc) {
      if (accNegated) {
        return addend - acc;
      }
      return addend + acc;
    }
  }

  private static final Pattern SPLIT = Pattern.compile("\\s");
}
