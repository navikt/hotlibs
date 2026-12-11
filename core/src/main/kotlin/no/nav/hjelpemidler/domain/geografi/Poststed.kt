package no.nav.hjelpemidler.domain.geografi

import no.nav.hjelpemidler.text.isInteger
import no.nav.hjelpemidler.validation.Validator

data class Poststed(
    val postnummer: String,
    val poststed: String,
    val kommunenummer: String,
    val kommunenavn: String,
) {
    init {
        require(erGyldig(postnummer)) { "Ugyldig postnummer: '$postnummer'" }
        require(poststed.isNotBlank()) { "Ugyldig poststed: '$poststed'" }
        require(Kommune.erGyldig(kommunenummer)) { "Ugyldig kommunenummer: '$kommunenummer'" }
        require(kommunenavn.isNotBlank()) { "Ugyldig kommunenavn: '$kommunenavn'" }
    }

    companion object : Validator<String> {
        private const val LENGTH = 4

        override fun erGyldig(value: String): Boolean = value.length == LENGTH && value.isInteger()
    }
}