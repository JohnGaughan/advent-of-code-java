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

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;

@AdventOfCodeSolution(year = 2026, day = 1)
@Component
public class Year2026Day01 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    return calculate(pc, (a, b) -> b.count.compareTo(a.count));
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return calculate(pc, (a, b) -> a.count.compareTo(b.count));
  }

  private long calculate(final PuzzleContext pc, final Comparator<Element> comp) {
    final Map<Long, Long> elements = new HashMap<>();
    for (long n : il.linesAsLongs(pc)) {
      elements.compute(Long.valueOf(n), (k, v) -> (v == null) ? Long.valueOf(1) : Long.valueOf(1 + v.longValue()));
    }

    return elements.entrySet()
                   .stream()
                   .map(e -> new Element(e.getKey(), e.getValue()))
                   .sorted(comp)
                   .mapToLong(e -> e.id.longValue())
                   .limit(3)
                   .reduce(1, (a, b) -> a * b);
  }

  private record Element(Long id, Long count) {}
}
