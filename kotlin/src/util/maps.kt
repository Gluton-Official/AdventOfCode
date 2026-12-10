package util

import java.util.SortedMap

fun <K, V : Comparable<V>> Map<K, V>.sortedByValues(): SortedMap<K, V> = toSortedMap { firstKey, secondKey -> getValue(firstKey).compareTo(getValue(secondKey)) }
fun <K : Comparable<K>, V> Map<K, V>.sortedByKeys(): SortedMap<K, V> = toSortedMap { firstKey, secondKey -> firstKey.compareTo(secondKey) }

fun <K, V> SortedMap<K, V>.take(n: Int) = subMap(firstKey(), keys.toList()[n])
fun <K, V> SortedMap<K, V>.takeLast(n: Int) = reversed().subMap(lastKey(), keys.toList().asReversed()[n])

inline fun <K, V, R> Map<out K, V>.mapValuesNotNull(transform: (Map.Entry<K, V>) -> R?): Map<K, R> {
    return mapValuesNotNullTo(LinkedHashMap(mapCapacity(size)), transform)
}
inline fun <K, V, R, M : MutableMap<in K, in R>> Map<out K, V>.mapValuesNotNullTo(destination: M, transform: (Map.Entry<K, V>) -> R?): M {
    return entries.associateByNotNullTo(destination, { it.key }, transform)
}

/** From [kotlin.collections.mapCapacity] */
fun mapCapacity(expectedSize: Int): Int = when {
    expectedSize < 0 -> expectedSize
    expectedSize < 3 -> expectedSize + 1
    expectedSize < INT_MAX_POWER_OF_TWO -> ((expectedSize / 0.75F) + 1.0F).toInt()
    else -> Int.MAX_VALUE
}
private const val INT_MAX_POWER_OF_TWO: Int = 1 shl (Int.SIZE_BITS - 2)
