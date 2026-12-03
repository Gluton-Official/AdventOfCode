package util

import java.util.SortedMap

fun <K, V : Comparable<V>> Map<K, V>.sortedByValues(): SortedMap<K, V> = toSortedMap { firstKey, secondKey -> getValue(firstKey).compareTo(getValue(secondKey)) }
fun <K : Comparable<K>, V> Map<K, V>.sortedByKeys(): SortedMap<K, V> = toSortedMap { firstKey, secondKey -> firstKey.compareTo(secondKey) }

fun <K, V> SortedMap<K, V>.take(n: Int) = subMap(firstKey(), keys.toList()[n])
fun <K, V> SortedMap<K, V>.takeLast(n: Int) = reversed().subMap(lastKey(), keys.toList().asReversed()[n])
