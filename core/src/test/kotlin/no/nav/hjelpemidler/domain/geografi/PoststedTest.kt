package no.nav.hjelpemidler.domain.geografi

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import no.nav.hjelpemidler.serialization.jackson.jsonMapper
import no.nav.hjelpemidler.test.testFactory
import org.junit.jupiter.api.TestFactory
import tools.jackson.module.kotlin.readValue
import kotlin.test.Test

class PoststedTest {
    @Test
    fun `Deserialiserer respons fra poststed-endepunkt`() {
        val result = jsonMapper.readValue<Poststed>(
            """
            {
              "postnummer": "1165",
              "poststed": "OSLO",
              "kommunenummer": "0301",
              "kommunenavn": "OSLO",
              "kommunenr": "0301"
            }
            """.trimIndent(),
        )

        result shouldBe Poststed(
            postnummer = "1165",
            poststed = "OSLO",
            kommunenummer = "0301",
            kommunenavn = "OSLO",
        )
    }

    @TestFactory
    fun `Postnummer består av fire siffer`() = testFactory(
        sequenceOf(
            "",
            "    ",
            "999",
            "99999",
            "\t9999\t",
            "abcd",
            "ABCD",
        ),
        { "Postnummer: '$it' er ugyldig" },
    ) {
        shouldThrow<IllegalArgumentException> {
            Poststed(
                postnummer = it,
                poststed = "OSLO",
                kommunenummer = "0301",
                kommunenavn = "OSLO",
            )
        }
    }

    @TestFactory
    fun `Kommunenummer består av fire siffer`() = testFactory(
        sequenceOf(
            "",
            "    ",
            "999",
            "99999",
            "\t9999\t",
            "abcd",
            "ABCD",
        ),
        { "Kommunenummer: '$it' er ugyldig" },
    ) {
        shouldThrow<IllegalArgumentException> {
            Poststed(
                postnummer = "1165",
                poststed = "OSLO",
                kommunenummer = it,
                kommunenavn = "OSLO",
            )
        }
    }
}
