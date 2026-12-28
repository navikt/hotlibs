package no.nav.hjelpemidler.core

/**
 * Wrapper for en enkelt verdi.
 */
interface ValueWrapper<out T : Any> {
    val value: T
}

fun Iterable<ValueWrapper<Int>>.toIntArray(): IntArray = map { it.value }.toIntArray()
fun Iterable<ValueWrapper<Long>>.toLongArray(): LongArray = map { it.value }.toLongArray()
fun Iterable<ValueWrapper<Number>>.toStringArray(): Array<String> = map { it.value.toString() }.toTypedArray<String>()
inline fun <reified T : Any> Iterable<ValueWrapper<T>>.toValueArray(): Array<T> = map { it.value }.toTypedArray<T>()
