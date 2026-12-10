package util

import kotlin.experimental.ExperimentalTypeInference

typealias List2D<T> = List<List<T>>
typealias Iterable2D<T> = Iterable<Iterable<T>>

val <T> List2D<T>.width: Int get() = rowOrNull(0)?.size ?: 0
val <T> List2D<T>.height: Int get() = size

operator fun <T> List2D<T>.get(row: Int, column: Int): T = this[row][column]
operator fun <T> List2D<T>.get(position: Position): T = get(position.row, position.column)
operator fun <T> List2D<T>.get(vector: Vector2<Int>): T = get(vector.y, vector.x)
fun <T> List2D<T>.getOrNull(row: Int, column: Int): T? = getOrNull(row)?.getOrNull(column)
fun <T> List2D<T>.getOrNull(position: Position): T? = getOrNull(position.row, position.column)
fun <T> List2D<T>.getOrNull(vector: Vector2<Int>): T? = getOrNull(vector.y, vector.x)

operator fun <T> List<MutableList<T>>.set(row: Int, column: Int, value: T) { this[row][column] = value }
operator fun <T> List<MutableList<T>>.set(position: Position, value: T) { this[position.row, position.column] = value }
operator fun <T> List<MutableList<T>>.set(vector: Vector2<Int>, value: T) { this[vector.y][vector.x] = value }
fun <T> List<MutableList<T>>.trySet(row: Int, column: Int, value: T): Boolean =
    getOrNull(row, column)?.also { this[row, column] = value } != null
fun <T> List<MutableList<T>>.trySet(position: Position, value: T): Boolean =
    getOrNull(position)?.also { this[position] = value } != null

fun <T> List<MutableList<T>>.update(row: Int, column: Int, action: (T) -> T) { this[row][column] = action(this[row][column]) }
fun <T> List<MutableList<T>>.update(position: Position, action: (T) -> T) { this[position] = action(this[position]) }

fun <T, R : Iterable<T>> List<R>.row(index: Int): R = this[index]
fun <T> Iterable<List<T>>.column(index: Int): List<T> = map { row -> row[index] }

fun <T, R : Iterable<T>> List<R>.rowOrNull(index: Int): R? = getOrNull(index)
fun <T> Iterable<List<T>>.columnOrNull(index: Int): List<T>? = map { row ->
    if (index in row.indices) row[index] else return null
}

fun <T, C : List<T>> MutableList<C>.addRow(value: C) = add(value)
fun <T> Iterable<MutableList<T>>.addColumn(value: Iterable<T>): List<Boolean> =
    zip(value) { row, columnElement ->
        row.add(columnElement)
    }

fun <T> List2D<T>.rows(): List2D<T> = this
fun <T> Collection<List<T>>.columns(): List2D<T> = List(firstOrNull()?.size ?: 0) { column ->
    map { row -> row[column] }
}

fun Collection<CharSequence>.columnStrings(): List<String> =
    first().indices.map { columnIndex ->
        buildString {
            this@columnStrings.forEach { row ->
                append(row[columnIndex])
            }
        }
    }

fun <T> Collection<List<T>>.transposed() = columns()
fun Collection<CharSequence>.transposedStrings() = columnStrings()

// TODO: use generics for iterable children
fun <T> Iterable2D<T>.forEach2D(action: (T) -> Unit) {
    forEach { row -> row.forEach(action) }
}
fun <T> Iterable2D<T>.forEach2DIndexed(action: (Position, T) -> Unit) {
    forEachIndexed { rowIndex, row ->
        row.forEachIndexed { columnIndex, it -> action(Position(rowIndex, columnIndex), it) }
    }
}

fun <T> Iterable2D<T>.onEach2D(action: (T) -> Unit) =
    onEach { row -> row.forEach(action) }

fun <T> Iterable2D<T>.find2D(action: (T) -> Boolean): T? = firstNotNullOfOrNull { row -> row.find(action) }
fun <T> Iterable2D<T>.find2DIndexed(action: (Position, T) -> Boolean): T? =
    firstNotNullOfOrNullIndexed { rowIndex, row ->
        row.findIndexed { columnIndex, it -> action(Position(rowIndex, columnIndex), it) }
    }

fun <T> Iterable2D<T>.positionOf(value: T): Position? {
    var position: Position? = null
    find2DIndexed { currentPosition, currentValue ->
        if (currentValue == value) {
            position = currentPosition
            true
        } else false
    }
    return position
}

fun <T, R : Any> Iterable2D<T>.firstNotNullOf2D(action: (T) -> R?): R = firstNotNullOf { row -> row.firstNotNullOfOrNull(action) }
fun <T, R : Any> Iterable2D<T>.firstNotNullOf2DIndexed(action: Position.(T) -> R?): R =
    firstNotNullOfIndexed { rowIndex, row ->
        row.firstNotNullOfOrNullIndexed { columnIndex, it -> Position(rowIndex, columnIndex).action(it) }
    }

fun <T, R : Any> Iterable2D<T>.firstNotNullOfOrNull2D(action: (T) -> R?): R? = firstNotNullOfOrNull { row -> row.firstNotNullOfOrNull(action) }
fun <T, R : Any> Iterable2D<T>.firstNotNullOfOrNull2DIndexed(action: Position.(T) -> R?): R? =
    firstNotNullOfOrNullIndexed { rowIndex, row ->
        row.firstNotNullOfOrNullIndexed { columnIndex, it -> Position(rowIndex, columnIndex).action(it) }
    }

fun <T, R> Iterable2D<T>.fold2D(initial: R, operation: (R, T) -> R): R =
    fold(initial) { accumulator, row ->
        row.fold(accumulator, operation)
    }
fun <T, R> Iterable2D<T>.fold2DIndexed(initial: R, operation: (Position, R, T) -> R): R =
    foldIndexed(initial) { rowIndex, accumulator, row ->
        row.foldIndexed(accumulator) { columnIndex, accumulator, element ->
            operation(Position(rowIndex, columnIndex), accumulator, element)
        }
    }

fun Iterable2D<Int>.sum2D(): Int = fold2D(0, { acc, element -> acc + element })
fun Iterable2D<Long>.sum2D(): Long = fold2D(0L, { acc, element -> acc + element })

fun <T> Iterable2D<T>.sumOf2D(selector: (T) -> Int): Int = fold2D(0, { acc, element -> acc + selector(element) })
fun <T> Iterable2D<T>.sumOf2D(selector: (T) -> Long): Long = fold2D(0L, { acc, element -> acc + selector(element) })

@JvmName("sumOf2DIndexedInt")
fun <T> Iterable2D<T>.sumOf2DIndexed(selector: (Position, T) -> Int): Int = fold2DIndexed(0) { position, acc, element ->
    acc + selector(position, element)
}
@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("sumOf2DIndexedLong")
fun <T> Iterable2D<T>.sumOf2DIndexed(selector: (Position, T) -> Long): Long = fold2DIndexed(0L) { position, acc, element ->
    acc + selector(position, element)
}

fun <T> Iterable2D<T>.count2D(): Int = sumOf { it.count() }
fun <T> Iterable2D<T>.count2D(predicate: (T) -> Boolean): Int = sumOf { row -> row.count(predicate) }
fun <T> Iterable2D<T>.count2DIndexed(predicate: (Position, T) -> Boolean): Int = sumOf2DIndexed { position, element ->
    if (predicate(position, element)) 1 else 0
}

fun <T : Comparable<T>> Iterable2D<T>.max2D(): T? = fold2D(null) { acc, element ->
    if (acc == null || element > acc) element else acc
}

fun <T, R : Comparable<R>> Iterable2D<T>.maxBy2D(selector: (T) -> R): T? = fold2D<T, Pair<T, R>?>(null) { currentMax, element ->
    val selectedElement = element to selector(element)
    if (currentMax == null || selectedElement.second > currentMax.second) selectedElement else currentMax
}?.first
fun <T, R : Comparable<R>> Iterable2D<T>.maxOf2D(selector: (T) -> R): R? = fold2D(null) { currentMaxValue, element ->
    val value = selector(element)
    if (currentMaxValue == null || value > currentMaxValue) value else currentMaxValue
}

fun <T, R> Iterable2D<T>.map2D(transform: (T) -> R): List2D<R> = map { row -> row.map(transform) }
fun <R> Iterable<CharSequence>.mapStrings2D(transform: (Char) -> R): List2D<R> = map { row -> row.map(transform) }
fun <T, R> Iterable2D<T>.map2DIndexed(transform: (Position, T) -> R): List2D<R> = mapIndexed { rowIndex, row ->
    row.mapIndexed { columnIndex, element -> transform(Position(rowIndex, columnIndex), element) }
}
fun <R> Iterable<CharSequence>.mapStrings2DIndexed(transform: (Position, Char) -> R): List2D<R> =
    mapIndexed { rowIndex, row ->
        row.mapIndexed { columnIndex, char -> transform(Position(rowIndex, columnIndex), char) }
    }

fun <T, R> Iterable<T>.zip2D(vertical: Iterable<R>): List2D<Pair<T, R>> =
    vertical.map { rowElement -> map { it to rowElement } }
fun <T, R, V> Iterable<T>.zip2D(vertical: Iterable<R>, transform: Pair<T, R>.() -> V): List2D<V> =
    vertical.map { rowElement -> map { transform(it to rowElement) } }

fun <T> Iterable<T>.zipTo2D(): List2D<Pair<T, T>> =
    map { rowElement -> map { it to rowElement } }
fun <T, R> Iterable<T>.zipTo2D(transform: Pair<T, T>.() -> R): List2D<R> =
    map { rowElement -> map { transform(it to rowElement) } }

fun Iterable2D<Char>.toString2D(): String = buildString {
    this@toString2D.forEachIndexed { index, row ->
        if (index != 0) append("\n")
        append(String(row.toList().toCharArray()))
    }
}
fun <T> Iterable2D<T>.prettyToString2D(transform: ((Position, T) -> String)? = null): String = buildString {
    append('[')
    this@prettyToString2D.forEachIndexed { rowIndex, row ->
        if (rowIndex != 0) append(",\n ")
        if (transform != null) {
            row.forEachIndexed { columnIndex, element ->
                append(transform(Position(rowIndex, columnIndex), element))
                append(" ")
            }
        } else {
            append(row)
        }
    }
    append(']')
}
fun <T> List2D<T>.toGridString(
    elementWidth: Int? = null,
    rowSeparator: Char? = null,
    columnSeparator: String = " ",
    transform: ((Position, T) -> String)? = null
) = buildString {
    val maxElementWidth = elementWidth ?: this@toGridString.maxOf2D {
        it.toString().length
    } ?: error("Unable to compute max element width")
    val columnSeparatorPaddingForRowSeparators = " ".repeat(columnSeparator.length)
    val rowSeparatorString = if (rowSeparator != null) {
        buildString {
            indices.forEach { columnIndex ->
                if (columnIndex != 0) append(columnSeparatorPaddingForRowSeparators)
                append(rowSeparator.toString().padEnd(maxElementWidth))
            }
        }
    } else null
    this@toGridString.forEachIndexed { rowIndex, row ->
        if (rowIndex != 0) {
            appendLine()
            if (rowSeparatorString != null) {
                append(rowSeparatorString)
            }
        }
        row.forEachIndexed { columnIndex, value ->
            if (columnIndex != 0) append(columnSeparator)
            val stringValue = if (transform != null) {
                transform(Position(rowIndex, columnIndex), value)
            } else {
                value.toString()
            }
            append(stringValue.padEnd(maxElementWidth))
        }
    }
}

fun <C : List<MutableList<T>>, T> C.setAllAs(positions: Iterable<Position>, value: T) = apply {
    positions.forEach { (row, column) -> this[row][column] = value }
}
fun <C : List<MutableList<T>>, T> C.setAllAs(positions: Iterable<Pair<Position, T>>) = apply {
    positions.forEach { (position, value) -> this[position.row][position.column] = value }
}
