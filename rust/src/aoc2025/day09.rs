use std::cmp::max;
use std::collections::HashSet;
use std::ops::RangeInclusive;
use std::str::Lines;
use indoc::indoc;
use crate::util::aocpuzzle::{AOCPuzzle, Test};
use crate::util::ranges::CondensableRangeVec;

type Position = (usize, usize);
type BoundingBox = (Position, Position);

struct Day09;

impl Day09 {
    fn parse(input: Lines<'_>) -> Vec<Position> {
        input.map(|line| {
            line.split_once(',')
                .map(|(x, y)| (x.parse().unwrap(), y.parse().unwrap()))
                .unwrap()
        }).collect()
    }

    fn vectorize(red_tile: Position) -> usize {
        let (x, y) = red_tile;
        x * x + y * y
    }

    fn area(bounds: BoundingBox) -> usize {
        let ((x1, y1), (x2, y2)) = bounds;
        (((x2 as isize - x1 as isize).abs() + 1) * ((y2 as isize - y1 as isize).abs() + 1)) as usize
    }

    fn create_rectangles(red_tiles: &Vec<Position>) -> Vec<(usize, BoundingBox)> {
        let mut rectangles: HashSet<(usize, BoundingBox)> = HashSet::new();
        for &first in red_tiles {
            for &second in red_tiles {
                if first == second { continue; }
                let mut bounds = [first, second];
                bounds.sort_by_key(|&red_tile| Self::vectorize(red_tile));
                let area = Self::area((bounds[0], bounds[1]));
                rectangles.insert((area, (bounds[0], bounds[1])));
            }
        }
        rectangles.into_iter().collect()
    }

    fn splice_zones(inclusion_zones: &Vec<BoundingBox>, exclusion_zones: &Vec<BoundingBox>) -> Vec<Vec<RangeInclusive<usize>>> {
        let mut inclusion_slivers = vec![];
        for &((min_x, min_y), (max_x, max_y)) in inclusion_zones {
            let y_range_sliver = min_y..=max_y;
            for x in min_x..max_x {
                if x > inclusion_slivers.len() {
                    inclusion_slivers.resize_with(x, || vec![])
                }
                inclusion_slivers[x].push(y_range_sliver.clone());
            }
        }
        let inclusion_slivers = inclusion_slivers.iter().map(|inclusion_sliver| {
            inclusion_sliver.clone().condense()
        }).collect::<Vec<_>>();

        let mut exclusion_slivers = vec![];
        for &((min_x, min_y), (max_x, max_y)) in exclusion_zones {
            let y_range_sliver = min_y..=max_y;
            for x in min_x..max_x {
                if x > exclusion_slivers.len() {
                    exclusion_slivers.resize_with(x, || vec![])
                }
                exclusion_slivers[x].push(y_range_sliver.clone());
            }
        }
        let exclusion_slivers = exclusion_slivers.iter().map(|exclusion_sliver| {
            exclusion_sliver.clone().condense()
        }).collect::<Vec<_>>();
        //
        // let inclusion_slivers = inclusion_slivers.iter().zip(exclusion_slivers).map(|(inclusion_sliver, exclusion_sliver)| {
        //     let mut inclusion_sliver = inclusion_sliver.clone();
        //     for exclusion_range in exclusion_sliver {
        //         for inclusion_range in inclusion_sliver.clone() {
        //             match inclusion_range.subtract(&exclusion_range) {
        //                 Some((range1, Some(range2))) => {}
        //                 Some((range, None)) => {}
        //                 None => {}
        //             }
        //         }
        //     }
        // }).collect();

        inclusion_slivers
    }

    fn condense_ranges(range1: &RangeInclusive<usize>, range2: &RangeInclusive<usize>) -> (RangeInclusive<usize>, Option<RangeInclusive<usize>>) {
        if range1.contains(range2.start()) {
            // range1: |-----|      |  |---------------|
            // range2:     |-----|  |       |------|
            // result: |---------|  |  |---------------|
            (*range1.start()..=*max(range1.end(), range2.end()), None)
        } else if range2.contains(range1.end()) {
            // range2: |-----|      |  |---------------|
            // range1:     |-----|  |       |------|
            // result: |---------|  |  |---------------|
            (*range2.start()..=*max(range1.end(), range2.end()), None)
        } else {
            (range1.clone(), Some(range2.clone()))
        }
    }

    // fn overlap(first: BoundingBox, second: BoundingBox) -> bool {
    //
    // }

    /// returns (exclusion, inclusion)
    fn compute_bounding_boxes(red_tiles: &Vec<Position>) -> (Vec<BoundingBox>, Vec<BoundingBox>) {
        let mut red_tiles = red_tiles.clone();
        red_tiles.push(*red_tiles.first().unwrap());
        let mut positive_bounding_boxes = vec![];
        let mut negative_bounding_boxes = vec![];
        let mut min_y_direction = None;
        for positions in red_tiles.windows(2) {
            let &[p1, p2] = positions else { panic!() };
            if p1.1 != p2.1 { continue; } // must have same y

            let y = p1.1;
            let mut x_range = [p1.0, p2.0];
            x_range.sort();

            let direction = (p1.0 as isize - p2.0 as isize).signum();
            match direction {
                -1 => negative_bounding_boxes.push(((x_range[0], 0_usize), (x_range[1], y - 1))),
                1 => positive_bounding_boxes.push(((x_range[0], 0_usize), (x_range[1], y))),
                _ => {}
            }

            if let Some((min_y, _)) = min_y_direction {
                if y < min_y {
                    min_y_direction = Some((y, direction));
                }
            } else {
                min_y_direction = Some((y, direction));
            }
        }

        // the top-most edge's direction determines the clockwise-ness
        // where a positive edge is clockwise,
        // and the bounding box created from said edge is an exclusion area
        // therefore, positive bounding boxes for a clockwise perimeter would be exclusion zones
        let min_y_direction = min_y_direction.unwrap().1;
        // (exclusion, inclusion)
        match min_y_direction {
            -1 => (negative_bounding_boxes, positive_bounding_boxes),
            1 => (positive_bounding_boxes, negative_bounding_boxes),
            _ => panic!()
        }
    }
}

impl AOCPuzzle<09, 2025> for Day09 {
    fn part1_tests(&self) -> Vec<Test> {
        vec![
            Test {
                expected: 50,
                input: indoc! {"
                    7,1
                    11,1
                    11,7
                    9,7
                    9,5
                    2,5
                    2,3
                    7,3
                "}.trim().into()
            }
        ]
    }
    fn part1(&self, input: Lines<'_>) -> usize {
        let red_tiles = Self::parse(input);
        let rectangles = Self::create_rectangles(&red_tiles);
        rectangles.iter().max_by_key(|&(area, _)| area).unwrap().0
    }

    fn part2_tests(&self) -> Vec<Test> {
        vec![
         Test {
                expected: 9,
                input: indoc! {"
                    1,1
                    3,1
                    3,3
                    1,3
                "}.trim().into()
            },
            Test {
                expected: 24,
                input: indoc! {"
                    7,1
                    11,1
                    11,7
                    9,7
                    9,5
                    2,5
                    2,3
                    7,3
                "}.trim().into()
            }
        ]
    }
    fn part2(&self, input: Lines<'_>) -> usize {
        let red_tiles = Self::parse(input);
        let (exclusion_zones, inclusion_zones) = Self::compute_bounding_boxes(&red_tiles);
        let mut rectangles = Self::create_rectangles(&red_tiles);
        rectangles.sort_by_key(|&(area, _)| area);
        // rectangles.iter().find(|(_, rectangle)| {
        //     !exclusion_zones.iter().all(|bb| {
        //
        //     })
        // }).unwrap().0
        0
    }
}

#[cfg(test)]
mod test {
    use crate::util::aocpuzzle::AOCPuzzleRunner;
    use super::*;

    #[test]
    fn test_part1() {
        let day = Day09 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part1();
        assert!(success);
        if success {
            // runner.run_part1();
            assert_eq!(4749929916, runner.run_part1());
        }
    }

    #[test]
    fn test_part2() {
        let day = Day09 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part2();
        assert!(success);
        if success {
            runner.run_part2();
            // assert_eq!(, runner.run_part2());
        }
    }
}