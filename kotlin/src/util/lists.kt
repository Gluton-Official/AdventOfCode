package util

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlin.collections.indexOfFirst
import kotlin.collections.indexOfLast

fun <T> MutableList<T>.update(index: Int, action: (T) -> T) {
    this[index] = action(this[index])
}

fun <T> Iterable<T>.counts(): Map<T, Int> = groupBy { it }.mapValues { it.value.size }
fun Iterable<Int>.product(): Long = fold(1) { acc, it -> acc * it }

fun <C : Collection<T>, T> C.notEmptyOrNull(): C? = ifEmpty { null }

fun <T> Collection<T>.takeLast(n: Int): List<T> = reversed().take(n)

fun <C : Iterable<T>, T> C.indexOfFirstNull(): Int = indexOfFirst { it == null }
fun <C : Iterable<T>, T> C.indexOfFirstNotNull(): Int = indexOfFirst { it != null }
fun <C : Iterable<T>, T> C.indexOfLastNull(): Int = indexOfLast { it == null }
fun <C : Iterable<T>, T> C.indexOfLastNotNull(): Int = indexOfLast { it != null }

fun <C : Iterable<T>, T, R : Any> C.firstNotNullOfIndexed(predicate: (Int, T) -> R?): R {
    var index = 0
    return firstNotNullOf { predicate(index++, it) }
}

fun <C : Iterable<T>, T, R : Any> C.firstNotNullOfOrNullIndexed(predicate: (Int, T) -> R?): R? {
    var index = 0
    return firstNotNullOfOrNull { predicate(index++, it) }
}

fun <C : Iterable<T>, T> C.findIndexed(predicate: (Int, T) -> Boolean): T? {
    var index = 0
    return find { predicate(index++, it) }
}

fun <T> Iterable<T>.filterNotEquals(vararg values: T): List<T> {
    return filterNot { it in values }
}

fun <T> List<T>.cyclicIterator(): Iterator<T> = asCyclicSequence().iterator()
fun <T> List<T>.asCyclicSequence(): Sequence<T> {
    var index = 0
    return generateSequence {
        index %= size
        get(index++)
    }
}

fun <T> List<T>.toPair(): Pair<T, T> = zipWithNext().single()

fun <T : CharSequence> T.consume(action: (T, Char) -> T) {
    var remains = this
    while (remains.any()) {
        remains = action(remains, remains.first())
    }
}

fun <T : Iterable<R>, R> T.consume(action: (T, R) -> T) {
    var remains = this
    while (remains.any()) {
        remains = action(remains, remains.first())
    }
}

fun <T : Iterable<R>, R, C> T.consumeTo(destination: C, action: C.(T, R) -> T): C {
    var remains = this
    while (remains.any()) {
        remains = destination.action(remains, remains.first())
    }
    return destination
}

fun <T : CharSequence> T.consumeIndexed(action: (Int, T, Char) -> T) {
    val initialLength = length
    var remains = this
    while (remains.any()) {
        remains = action(initialLength - remains.length, remains, remains.first())
    }
}

fun <T : List<R>, R> T.consumeIndexed(action: (Int, T, R) -> T) {
    val initialLength = size
    var remains = this
    while (remains.any()) {
        remains = action(initialLength - remains.size, remains, remains.first())
    }
}

fun <T : List<R>, R, C> T.consumeIndexedTo(destination: C, action: C.(Int, T, R) -> T): C {
    val initialLength = size
    var remains = this
    while (remains.any()) {
        remains = destination.action(initialLength - remains.size, remains, remains.first())
    }
    return destination
}

fun <T> Iterable<T>.collectionSizeOrDefault(default: Int): Int = if (this is Collection<*>) size else default

inline fun <K, V> Iterable<K>.associateWithNotNull(valueSelector: (K) -> V?): Map<K, V> {
    val result = LinkedHashMap<K, V>(mapCapacity(collectionSizeOrDefault(10)).coerceAtLeast(16))
    return associateWithNotNullTo(result, valueSelector)
}
inline fun <K, V, M : MutableMap<in K, in V>> Iterable<K>.associateWithNotNullTo(destination: M, valueSelector: (K) -> V?): M {
    for (element in this) {
        val value = valueSelector(element)
        if (value != null) destination[element] = value
    }
    return destination
}
inline fun <T, K, V, M : MutableMap<in K, in V>> Iterable<T>.associateByNotNullTo(destination: M, keySelector: (T) -> K, valueTransform: (T) -> V?): M {
    for (element in this) {
        val value = valueTransform(element)
        if (value != null) destination[keySelector(element)] = value
    }
    return destination
}

fun <T> Iterable<T>.zipOrDefault(other: Iterable<T>, default: T): List<Pair<T, T>> =
    zipOrDefault(other, default) { t1, t2 -> t1 to t2 }

/** If the iterables are different lengths, the remaining elements are zipped with a default value */
inline fun <T, R> Iterable<T>.zipOrDefault(other: Iterable<T>, default: T, transform: (a: T, b: T) -> R): List<R> {
    val first = iterator()
    val second = other.iterator()
    val list = ArrayList<R>(maxOf(collectionSizeOrDefault(10), other.collectionSizeOrDefault(10)))
    while (first.hasNext() && second.hasNext()) {
        list.add(transform(first.next(), second.next()))
    }
    while (first.hasNext()) {
        list.add(transform(first.next(), default))
    }
    while (second.hasNext()) {
        list.add(transform(default, second.next()))
    }
    return list
}

/** If the iterables are different lengths, the remaining elements are taken from the longer iterable. */
inline fun <T> Iterable<T>.zipOrTake(other: Iterable<T>, transform: (a: T, b: T) -> T): List<T> {
    val first = iterator()
    val second = other.iterator()
    val list = ArrayList<T>(maxOf(collectionSizeOrDefault(10), other.collectionSizeOrDefault(10)))
    while (first.hasNext() && second.hasNext()) {
        list.add(transform(first.next(), second.next()))
    }
    while (first.hasNext()) {
        list.add(first.next())
    }
    while (second.hasNext()) {
        list.add(second.next())
    }
    return list
}

fun <R> CharSequence.zipWith(other: R): List<Pair<Char, R>> = map { it to other }
fun <T, R> Iterable<T>.zipWith(other: R): List<Pair<T, R>> = map { it to other }

fun <T, R, V> Iterable<T>.zipWith(other: R, transform: (Pair<T, R>) -> V): List<V> = map { transform(it to other) }

fun <R, C : MutableCollection<Pair<Char, R>>> CharSequence.zipWithTo(destination: C, other: R): C = mapTo(destination) { it to other }
fun <T, R, C : MutableCollection<Pair<T, R>>> Iterable<T>.zipWithTo(destination: C, other: R): C = mapTo(destination) { it to other }

fun <T, R, V> Iterable<T>.zipWithIndexed(other: R, transform: (Int, Pair<T, R>) -> V): List<V> =
    mapIndexed { index, it -> transform(index, it to other) }

fun <T> List<T>.chunkedSequence(size: Int): Sequence<List<T>> {
    return chunkedSequence(size) { it }
}
fun <T, R> List<T>.chunkedSequence(size: Int, transform: (List<T>) -> R): Sequence<R> {
    return windowedSequence(size, size, partialWindows = true, transform)
}
fun <T> List<T>.windowedSequence(size: Int, step: Int = 1, partialWindows: Boolean = false): Sequence<List<T>> =
    windowedSequence(size, step, partialWindows) { it }
fun <T, R> List<T>.windowedSequence(windowSize: Int, step: Int = 1, partialWindows: Boolean = false, transform: (List<T>) -> R): Sequence<R> {
    require(windowSize > 0 && step > 0)
    val windows = (if (partialWindows) indices else 0 until size - windowSize + 1) step step
    return windows.asSequence().map { index ->
        val end = index + windowSize
        val coercedEnd = if (end !in 0..size) size else end
        transform(subList(index, coercedEnd))
    }
}

// TODO: try to do automatic splitting
fun <T, R> Iterable<T>.mapParallel(transform: (T) -> R): List<R> =
    runBlocking { map { async(Dispatchers.IO) { transform(it) } }.awaitAll() }
fun <T> Iterable<T>.parallel(function: Iterable<T>.((T) -> Unit) -> Unit, transform: (T) -> Unit): Unit =
    runBlocking { buildList { this@parallel.function { add(async(Dispatchers.IO) { transform(it) }) } }.awaitAll() }
fun <T, R> Iterable<T>.parallel(function: Iterable<T>.((T) -> Deferred<R>) -> List<Deferred<R>>, transform: (T) -> R): List<R> =
    runBlocking { function { async(Dispatchers.IO) { transform(it) } }.awaitAll() }

fun <T> Iterable<T>.uniquePairs(): List<Pair<T, T>> = with(toMutableList()) {
    this@uniquePairs.flatMap { zipWith(it).also { removeFirst() } }
}
fun <T, R> Iterable<T>.uniquePairs(transform: Pair<T, T>.() -> R): List<R> = with(toMutableList()) {
    this@uniquePairs.flatMap { zipWith(it, transform).also { removeFirst() } }
}
fun <T, R> Iterable<T>.uniquePairsIndexed(transform: Pair<T, T>.(Position) -> R): List<R> =
    with(toMutableList()) {
        this@uniquePairsIndexed.flatMapIndexed { rowIndex, rowElement ->
            zipWithIndexed(rowElement) { columnIndex, pair ->
                pair.transform(Position(rowIndex, columnIndex))
            }.also { removeFirst() }
        }
    }

fun <T> List<T>.rotated(amount: Int): List<T> {
    val shift = amount.mod(size)
    if (shift == 0) return this
    return drop(shift) + take(shift)
}

fun <T> List<T>.permutations(size: Int): List<List<T>> {
    if (size < 0) error("Size cannot be negative: $size")
    when (size) {
        0 -> return emptyList()
        1 -> return map(::listOf)
    }
    val permutations = mutableListOf<List<T>>()
    for (current in this) {
        for (tail in permutations(size - 1)) {
            permutations.add(listOf(current) + tail)
        }
    }
    return permutations
}

fun Iterable<String>.prettyToString(): String = buildString {
    append('[')
    forEachIndexed { index, row ->
        if (index != 0) append(",\n ")
        append(row)
    }
    append(']')
}

fun <T> arrayDequeOf(vararg elements: T): ArrayDeque<T> = ArrayDeque(elements.toList())
