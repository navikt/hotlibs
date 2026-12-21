package no.nav.hjelpemidler.core

/**
 * Wrapper for en enkelt verdi.
 */
interface ValueType<T : Any> {
    val value: T
}

inline fun <reified T : Any> Iterable<ValueType<T>>.toValueArray(): Array<T> = map { it.value }.toTypedArray<T>()
