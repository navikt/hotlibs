package no.nav.hjelpemidler.core

/**
 * Wrapper for en enkelt verdi.
 */
interface ValueType<T : Any> {
    val value: T
}

fun Iterable<ValueType<Int>>.toIntArray(): IntArray = map { it.value }.toIntArray()
fun Iterable<ValueType<Long>>.toLongArray(): LongArray = map { it.value }.toLongArray()
inline fun <reified T : Any> Iterable<ValueType<T>>.toValueArray(): Array<T> = map { it.value }.toTypedArray<T>()
