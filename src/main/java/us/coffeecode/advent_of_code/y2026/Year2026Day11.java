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
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.LongRange;

@AdventOfCodeSolution(year = 2026, day = 11)
@Component
public class Year2026Day11 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    long acc = 2026;
    for (final Instruction inst : getInstructions(pc)) {
      acc = inst.apply(acc);
    }
    return acc;
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    List<LongRange> ranges = List.of(new LongRange(2026, 2026));
    for (final Instruction inst : getInstructions(pc).reversed()) {
      ranges = inst.applyReverse(ranges);
    }
    return ranges.stream()
                 .mapToLong(LongRange::sizeInclusive)
                 .sum();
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

    List<LongRange> applyReverse(final LongRange oldRange, final LongRange newRange) {
      final List<LongRange> results = new ArrayList<>();
      if (less) {
        final Optional<LongRange> newIntersection = newRange.intersection(new LongRange(Long.MIN_VALUE, value - 1));
        if (newIntersection.isPresent()) {
          results.add(newIntersection.get());
        }
        final Optional<LongRange> oldIntersection = oldRange.intersection(new LongRange(value, Long.MAX_VALUE));
        if (oldIntersection.isPresent()) {
          results.add(oldIntersection.get());
        }
      }
      else {
        final Optional<LongRange> newIntersection = newRange.intersection(new LongRange(value + 1, Long.MAX_VALUE));
        if (newIntersection.isPresent()) {
          results.add(newIntersection.get());
        }
        final Optional<LongRange> oldIntersection = oldRange.intersection(new LongRange(Long.MIN_VALUE, value));
        if (oldIntersection.isPresent()) {
          results.add(oldIntersection.get());
        }
      }
      return results;
    }
  }

  private record Instruction(long addend, boolean accNegated, Comparison comp) {

    public long apply(final long acc) {
      if ((comp == null) || comp.check(acc)) {
        if (accNegated) {
          return addend - acc;
        }
        return addend + acc;
      }
      return acc;
    }

    public List<LongRange> applyReverse(final List<LongRange> acc) {
      final List<LongRange> newRanges = new ArrayList<>(acc.size());
      for (final LongRange oldRange : acc) {
        final LongRange newRange = applyReverse(oldRange);
        if (comp == null) {
          newRanges.add(newRange);
        }
        else {
          newRanges.addAll(comp.applyReverse(oldRange, newRange));
        }
      }
      return LongRange.merge(newRanges);
    }

    private LongRange applyReverse(final LongRange range) {
      if (accNegated) {
        final long x1 = addend - range.getX1();
        final long x2 = addend - range.getX2();
        return new LongRange(Math.min(x1, x2), Math.max(x1, x2));
      }
      return new LongRange(range.getX1() - addend, range.getX2() - addend);
    }
  }

  private static final Pattern SPLIT = Pattern.compile("\\s");
}
