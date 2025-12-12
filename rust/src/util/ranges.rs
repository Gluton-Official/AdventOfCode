use std::cmp::max;
use std::ops::RangeInclusive;

pub trait CondensableRange<T> {
    fn condense_with(&self, other: &T) -> (T, Option<T>);
    fn sort_key(&self) -> &impl Ord;
}

impl<Idx: Ord> CondensableRange<RangeInclusive<Idx>> for RangeInclusive<Idx> {
    fn condense_with(&self, other: &RangeInclusive<Idx>) -> (RangeInclusive<Idx>, Option<RangeInclusive<Idx>>) {
        if self.contains(other.start()) {
            (*self.start()..=*max(self.end(), other.end()), None)
        } else if other.contains(self.end()) {
            (*other.start()..=*max(self.end(), other.end()), None)
        } else {
            (*self, Some(*other))
        }
    }
    fn sort_key(&self) -> &Idx {
        self.start()
    }
}

pub trait CondensableRangeIter<T> {
    fn condense(&self) -> Vec<T>;
}

impl<T> CondensableRangeIter<T> for Vec<T>
where T: CondensableRange<T> {
    fn condense(mut self) -> Vec<T> {
        self.sort_by_key(CondensableRange::sort_key);
        let acc = Vec::<T>::new();
        self.iter().fold(acc, |mut condensed_ranges, range| {
            if condensed_ranges.is_empty() {
                return vec![range];
            }

            let last_condensed_range = condensed_ranges.last().unwrap();
            match last_condensed_range.condense_with(range) {
                (condensed_range, None) => {
                    condensed_ranges.pop();
                    condensed_ranges.push(condensed_range);
                }
                (_, Some(_)) => condensed_ranges.push(range)
            }
            condensed_ranges
        })
    }
}

pub trait SubtractableRange<T> {
    fn subtract(&self, other: &T) -> Option<(T, Option<T>)>;
}

impl SubtractableRange<RangeInclusive<usize>> for RangeInclusive<usize> {
    fn subtract(&self, other: &RangeInclusive<usize>) -> Option<(RangeInclusive<usize>, Option<RangeInclusive<usize>>)> {
        if self.contains(other.start()) {
            if self.contains(other.end()) {
                // range1: |---------------|
                // range2:      |------|
                // result: |---|        |--|
                Some((*self.start()..=(*other.start() - 1), Some((*other.end() + 1)..=*self.end())))
            } else {
                // range1: |-----|
                // range2:     |-----|
                // result: |--|
                Some((*self.start()..=(*other.start() - 1), None))
            }
        } else if other.contains(self.end()) {
            if other.contains(self.start()) {
                // range2: |---------------|
                // range1:      |------|
                // result:     (no range)
                None
            } else {
                // range2: |-----|
                // range1:     |-----|
                // result:        |--|
                Some(((*other.end() + 1)..=*self.end(), None))
            }
        } else {
            Some((*self, None))
        }
    }
}
