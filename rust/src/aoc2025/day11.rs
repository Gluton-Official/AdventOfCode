use std::collections::{HashMap, VecDeque};
use std::str::Lines;
use indoc::indoc;
use crate::util::aocpuzzle::{AOCPuzzle, Test};

struct Day11;

impl Day11 {
    fn parse(input: Lines<'_>) -> HashMap<&str, Vec<&str>> {
        input.fold(HashMap::new(), |mut device_list, line| {
            let (device, attached_devices) = line.split_once(": ").unwrap();
            let attached_devices = attached_devices.split_whitespace().collect();
            device_list.insert(device, attached_devices);
            device_list
        })
    }
}

impl AOCPuzzle<11, 2025> for Day11 {
    fn part1_tests(&self) -> Vec<Test> {
        vec![
            Test {
                expected: 5,
                input: indoc! {"
                    aaa: you hhh
                    you: bbb ccc
                    bbb: ddd eee
                    ccc: ddd eee fff
                    ddd: ggg
                    eee: out
                    fff: out
                    ggg: out
                    hhh: ccc fff iii
                    iii: out
                "}.trim().into()
            }
        ]
    }
    fn part1(&self, input: Lines<'_>) -> usize {
        let device_list = Self::parse(input);
        let mut paths: VecDeque<&str> = VecDeque::new();
        let mut num_paths = 0;
        paths.extend(device_list["you"].iter());
        while !paths.is_empty() {
            let device = paths.pop_front().unwrap();
            if device == "out" {
                num_paths += 1;
            } else {
                paths.extend(device_list[device].iter());
            }
        }
        num_paths
    }

    fn part2_tests(&self) -> Vec<Test> {
        vec![
            Test {
                expected: 2,
                input: indoc! {"
                    svr: aaa bbb
                    aaa: fft
                    fft: ccc
                    bbb: tty
                    tty: ccc
                    ccc: ddd eee
                    ddd: hub
                    hub: fff
                    eee: dac
                    dac: fff
                    fff: ggg hhh
                    ggg: out
                    hhh: out
                "}.trim().into()
            }
        ]
    }
    fn part2(&self, input: Lines<'_>) -> usize {
        let device_list = Self::parse(input);
        let mut path_counts = HashMap::<(&str, bool, bool), usize>::new();
        let mut paths: VecDeque<(&str, bool, bool)> = VecDeque::new();
        paths.push_back(("svr", false, false));
        // paths.extend(device_list["svr"].iter().map(|&device| {
        //     let path = (device, device == "dac", device == "fft");
        //     path_counts.insert(path, 1);
        //     path
        // }));
        while !paths.is_empty() {
            // println!("{paths:?}");
            let path = paths.pop_back().unwrap();
            if path_counts.contains_key(&path) { continue; }
            match path {
                ("out", true, true) => {
                    path_counts.insert(path, 1);
                },
                ("out", _, _) => {}
                _ => {
                    let children_path_count = device_list[path.0].iter().try_fold(0, |children_paths, &device| {
                        let next_path = match device {
                            "dac" => (device, path.1, true),
                            "fft" => (device, true, path.2),
                            _ => (device, path.1, path.2)
                        };
                        // let &(mut next_path_count) = path_counts.get(&next_path).unwrap_or(&0);
                        // if let Some(&path_count) = path_counts.get(&path) {
                        //     next_path_count += path_count;
                        // } else {
                        //     path_counts.insert(path, 1);
                        //     paths.push_back(path);
                        //     paths.push_back(next_path)
                        // }
                        // path_counts.insert(next_path, next_path_count);

                        if let Some(path_count) = path_counts.get(&next_path) {
                            Some(children_paths + path_count)
                        } else {
                            paths.push_back(path);
                            paths.push_back(next_path);
                            None
                        }
                    });
                    if let Some(children_path_count) = children_path_count {
                        path_counts.insert(path, children_path_count);
                    }
                }
            }
        }
        println!("{path_counts:?}");
        path_counts[&("out", true, true)]
    }
    // fn reversed_part2(&self, input: Lines<'_>) -> usize {
    //     let reverse_device_list = input.fold(HashMap::<&str, HashSet<&str>>::new(), |mut reverse_device_list, line| {
    //         let (device, attached_devices) = line.split_once(": ").unwrap();
    //         let attached_devices = attached_devices.split_whitespace().collect::<Vec<_>>();
    //         for attached_device in attached_devices {
    //             if let Some(source_devices) = reverse_device_list.get_mut(attached_device) {
    //                 source_devices.insert(device);
    //             } else {
    //                 let mut source_devices = HashSet::new();
    //                 source_devices.insert(device);
    //                 reverse_device_list.insert(attached_device, source_devices);
    //             }
    //         }
    //         reverse_device_list
    //     });
    //     let mut paths: VecDeque<(bool, bool, &str)> = VecDeque::new();
    //     paths.extend(reverse_device_list["out"].iter().map(|&device| {
    //         (device == "dac", device == "fft", device)
    //     }));
    //     let mut num_paths = 0;
    //     while !paths.is_empty() {
    //         // println!("{paths:?}");
    //         let path = paths.pop_front().unwrap();
    //         if path.2 == "svr" {
    //             if path.0 && path.1 {
    //                 num_paths += 1;
    //             }
    //         } else if let Some(source_devices) = reverse_device_list.get(path.2) {
    //             paths.extend(source_devices.iter().map(|&device| {
    //                 match device {
    //                     "dac" => (true, path.1, device),
    //                     "fft" => (path.0, true, device),
    //                     _ => (path.0, path.1, device)
    //                 }
    //             }));
    //         }
    //     }
    //     num_paths
    // }
}

#[cfg(test)]
mod test {
    use crate::util::aocpuzzle::AOCPuzzleRunner;
    use super::*;

    #[test]
    fn test_part1() {
        let day = Day11 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part1();
        assert!(success);
        if success {
            // runner.run_part1();
            assert_eq!(701, runner.run_part1());
        }
    }

    #[test]
    fn test_part2() {
        let day = Day11 {};
        let runner = AOCPuzzleRunner::new(day);

        let success = runner.test_part2();
        assert!(success);
        if success {
            // runner.run_part2();
            // assert_eq!(, runner.run_part2());
        }
    }
}