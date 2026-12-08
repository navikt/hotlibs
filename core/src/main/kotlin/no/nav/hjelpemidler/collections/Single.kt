package no.nav.hjelpemidler.collections

/**
 * Returnerer det eneste elementet, eller `null` hvis samlingen er tom.
 *
 * I motsetning til [Collection.singleOrNull] gir ikke denne `null` ved flere elementer.
 *
 * @throws IllegalStateException hvis samlingen inneholder mer enn ett element.
 */
fun <T> Collection<T>.strictSingleOrNull(): T? =
    when (size) {
        0 -> null
        1 -> first()
        else -> error("Forventet 0 eller 1 element, men var $size")
    }

/**
 * Returnerer det eneste elementet som matcher [predicate], eller `null` hvis ingen matcher.
 *
 * I motsetning til [Iterable.singleOrNull] gir ikke denne `null` ved flere treff.
 *
 * @throws IllegalStateException hvis mer enn ett element matcher [predicate].
 */
inline fun <T> Iterable<T>.strictSingleOrNull(predicate: (T) -> Boolean): T? {
    var single: T? = null
    var found = false
    for (element in this) {
        if (predicate(element)) {
            if (found) error("Forventet 0 eller 1 element som matcher, men fant flere")
            single = element
            found = true
        }
    }
    return single
}
