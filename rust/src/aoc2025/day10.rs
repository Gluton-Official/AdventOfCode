use std::str::Lines;
use indoc::indoc;
use regex::Regex;
use crate::util::aocpuzzle::{AOCPuzzle, Test};

struct Day10;

impl Day10 {
    fn parse(input: Lines<'_>) -> Vec<(Vec<bool>, Vec<Vec<usize>>, Vec<usize>)> {
        let regex = Regex::new(r"\[([.#]+)] ([\S\s]+?) \{([\d,]+)}").unwrap();
        input.map(|line| {
            let (_, [indicator_light_diagram, button_wiring_schematics, joltage_requirements]) = regex.captures(line).unwrap().extract();
            let indicator_lights = indicator_light_diagram.bytes().map(|byte| {
                match byte as char {
                    '#' => true,
                    '.' => false,
                    _ => panic!()
                }
            }).collect::<Vec<_>>();
            let button_wiring_schematics = button_wiring_schematics
                .split_whitespace()
                .map(|schematic| schematic
                        .trim_matches(&['(', ')'])
                        .split(',')
                        .map(|value| value.parse::<usize>().unwrap())
                        .collect::<Vec<_>>())
                .collect::<Vec<_>>();
            let joltage_requirements = joltage_requirements.split(',').map(|value| value.parse::<usize>().unwrap()).collect::<Vec<_>>();
            (indicator_lights, button_wiring_schematics, joltage_requirements)
        }).collect::<Vec<_>>()
    }
}

impl AOCPuzzle<10, 2025> for Day10 {
    fn part1_tests(&self) -> Vec<Test> {
        vec![
            Test {
                expected: 7,
                input: indoc! {"
                    [.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
                    [...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
                    [.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
                "}.trim().into()
            }
        ]
    }
    fn part1(&self, input: Lines<'_>) -> usize {
        let manual = Self::parse(input);
        manual.iter().map(|machine| {
            let (indicator_lights, button_wiring_schematics, _) = machine;
            // let button_wiring_schematics = button_wiring_schematics.iter().map(|button_wiring_schematic| {
            //     let lights = vec![false; indicator_lights.len()];
            //     button_wiring_schematic
            // }).collect();
            0
        }).sum()
    }

    fn part2_tests(&self) -> Vec<Test> {
        vec![
            Test {
                expected: 0,
                input: indoc! {"

                "}.trim().into()
            }
        ]
    }
    fn part2(&self, _input: Lines<'_>) -> usize {
        0
    }
}

#[cfg(test)]
mod test {
    use crate::util::aocpuzzle::AOCPuzzleRunner;
    use super::*;

    #[test]
    fn test_part1() {
        let day = Day10 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part1();
        assert!(success);
        if success {
            runner.run_part1();
            // assert_eq!(, runner.run_part1());
        }
    }

    #[test]
    fn test_part2() {
        let day = Day10 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part2();
        assert!(success);
        if success {
            runner.run_part2();
            // assert_eq!(, runner.run_part2());
        }
    }
}