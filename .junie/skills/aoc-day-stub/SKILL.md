---
name: aoc-day-stub
description: Create a new Advent of Code day stub (src/DayNN.kt) from the previous day's file. Use when the user asks to prepare, scaffold, or create DayNN.kt based on the previous day.
---

# AoC Day Stub

Given a new day number `NN` and the previous day `MM` (e.g. 06 and 05):

1. Read `src/DayMM.kt`.
2. Create `src/DayNN.kt` with the same structure (`fun main()`, `part1`, `part2`, test/real input reading and printing).
3. Replace the bodies of `part1` and `part2` with `return 0`.
4. Remove everything in `main` that is then unused: helper functions, maps, and variables from the previous day's solution (e.g. `instructionMap`, `parseInput`). Keep only `part1`, `part2`, `testInput`, and `input`.
5. Point the inputs at the new resources: `readInput("DayNN_test")` and `readInput("DayNN")` (files `resources/DayNN_test.txt` and `resources/DayNN.txt`). Do not leave `DayMM` references.
6. Stage the new file with git: `git add src/DayNN.kt` (also add the resource files if they exist). Do not commit unless asked.
7. Report briefly; compiling is optional.
