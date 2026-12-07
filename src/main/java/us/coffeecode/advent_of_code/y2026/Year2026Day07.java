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

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.microsoft.z3.Context;
import com.microsoft.z3.IntNum;
import com.microsoft.z3.Model;
import com.microsoft.z3.RealExpr;
import com.microsoft.z3.Status;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 7)
@Component
public class Year2026Day07 {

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

  /** Find a target location where the location is specified as a parameter. */
  @SuppressWarnings("unchecked")
  private String calculate(final PuzzleContext pc) {
    try (final Context ctx = new Context()) {
      final IntNum two = ctx.mkInt(2);

      final com.microsoft.z3.Solver solver = ctx.mkSolver();

      // Load the input rules and create all of the X and Y variables for them. We also need to use reals instead of
      // ints because while the input and final answers are all ints, several intermediate results are rationals
      // probably because of the "between" instructions using division by two.
      final Collection<InputRule> inputRules = getInput(pc);
      final Map<String, RealExpr> x_variables = new HashMap<>(2_048);
      final Map<String, RealExpr> y_variables = new HashMap<>(2_048);
      populateVariableNames(ctx, inputRules, x_variables, y_variables);

      // Convert each program input rule into two equation for X and Y.
      for (final InputRule rule : inputRules) {
        // Use local variables and "var" here otherwise this section turns into an unreadable mess.
        final var a_x = x_variables.get(rule.ids.getFirst());
        final var a_y = y_variables.get(rule.ids.getFirst());
        final var p_x = rule.p == null ? null : ctx.mkInt(rule.p.getX());
        final var p_y = rule.p == null ? null : ctx.mkInt(rule.p.getY());
        if (rule.ids.size() == 1) {
          // A = (x,y)
          solver.add(ctx.mkEq(a_x, p_x));
          solver.add(ctx.mkEq(a_y, p_y));
        }
        else if (rule.ids.size() == 2) {
          // A = B + (x,y)
          final var b_x = x_variables.get(rule.ids.getLast());
          final var b_y = y_variables.get(rule.ids.getLast());
          solver.add(ctx.mkEq(a_x, ctx.mkAdd(b_x, p_x)));
          solver.add(ctx.mkEq(a_y, ctx.mkAdd(b_y, p_y)));
        }
        else {
          // A is between B and C: 2A = B + C
          final var b_x = x_variables.get(rule.ids.get(1));
          final var b_y = y_variables.get(rule.ids.get(1));
          final var c_x = x_variables.get(rule.ids.getLast());
          final var c_y = y_variables.get(rule.ids.getLast());
          solver.add(ctx.mkEq(ctx.mkMul(two, a_x), ctx.mkAdd(b_x, c_x)));
          solver.add(ctx.mkEq(ctx.mkMul(two, a_y), ctx.mkAdd(b_y, c_y)));
        }
      }

      // Tell Z3 to solve the system of equations and retrieve the answer.
      if (solver.check() == Status.SATISFIABLE) {
        final String target = pc.getString("target");
        final Model model = solver.getModel();
        final var x = model.eval(x_variables.get(target), false);
        final var y = model.eval(y_variables.get(target), false);
        return x + "," + y;
      }
    }
    return "no solution found";
  }

  private void populateVariableNames(final Context ctx, final Collection<InputRule> inputRules, final Map<String, RealExpr> x_variables, final Map<String, RealExpr> y_variables) {
    // Get the unique location names from the input rules. Need to check all locations because some locations are only
    // ever referenced but not defined.
    final Set<String> ids = new HashSet<>(2_048);
    inputRules.stream()
              .map(InputRule::ids)
              .forEach(e -> ids.addAll(e));

    // For each location ID create separate X and Y variables.
    ids.stream()
       .forEach(s -> {
         x_variables.put(s, ctx.mkRealConst(s + "_x"));
         y_variables.put(s, ctx.mkRealConst(s + "_y"));
       });
  }

  /** Get each line in the file as an input rule. */
  private List<InputRule> getInput(final PuzzleContext pc) {
    return il.linesAsStrings(pc, SPLIT)
             .stream()
             .map(this::makeRule)
             .toList();
  }

  /** Given a line of input turn it into an input rule without any additional processing. */
  private final InputRule makeRule(final List<String> line) {
    // A is at (x,y)
    if ("at".equals(line.get(2))) {
      return new InputRule(List.of(line.getFirst()), Point2D.valueOf(line.get(3)));
    }
    // A is between B and C
    else if ("between".equals(line.get(2))) {
      return new InputRule(List.of(line.getFirst(), line.get(3), line.getLast()), null);
    }
    // A is (x,y) from B
    else {
      return new InputRule(List.of(line.getFirst(), line.getLast()), Point2D.valueOf(line.get(2)));
    }
  }

  /** Contains information about a single input rule corresponding to one line in the input file. */
  private record InputRule(List<String> ids, Point2D p) {}

  private static final Pattern SPLIT = Pattern.compile("\\s");
}
