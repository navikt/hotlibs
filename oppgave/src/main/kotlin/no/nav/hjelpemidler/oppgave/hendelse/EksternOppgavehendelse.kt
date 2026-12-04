package no.nav.hjelpemidler.oppgave.hendelse

import com.fasterxml.jackson.annotation.JsonAlias
import com.fasterxml.jackson.annotation.JsonIgnore
import no.nav.hjelpemidler.collections.enumSetOf
import no.nav.hjelpemidler.domain.enhet.Enhetsnummer
import no.nav.hjelpemidler.domain.id.BrukerId
import no.nav.hjelpemidler.domain.kodeverk.Kodeverk
import no.nav.hjelpemidler.domain.kodeverk.Tema
import no.nav.hjelpemidler.domain.organisasjon.Organisasjonsnummer
import no.nav.hjelpemidler.domain.organisasjon.Samhandlernummer
import no.nav.hjelpemidler.domain.person.Fødselsnummer
import no.nav.hjelpemidler.domain.person.NPID
import no.nav.hjelpemidler.domain.tilgang.NavIdent
import no.nav.hjelpemidler.domain.tilgang.UtførtAvId
import no.nav.hjelpemidler.oppgave.kodeverk.Oppgaveprioritet
import no.nav.hjelpemidler.oppgave.kodeverk.Oppgavetype
import org.threeten.extra.LocalDateRange
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Oppgavehendelser slik de kommer på Kafka-topic `oppgavehandtering.oppgavehendelse-v1`.
 *
 * @see <a href="https://github.com/navikt/oppgave/blob/master/src/main/java/no/nav/oppgave/infrastruktur/kafka/OppgaveKafkaAivenRecord.java">OppgaveKafkaAivenRecord.java</a>
 */
data class EksternOppgavehendelse(
    val hendelse: Hendelse,
    @JsonAlias("utfortAv")
    val utførtAv: UtførtAv,
    val oppgave: Oppgave,
) {
    data class Hendelse(
        val hendelsestype: Type,
        val tidspunkt: LocalDateTime,
    ) {
        val isOpprettet: Boolean @JsonIgnore get() = hendelsestype == Type.OPPGAVE_OPPRETTET
        val isEndret: Boolean @JsonIgnore get() = hendelsestype == Type.OPPGAVE_ENDRET
        val isFerdigstilt: Boolean @JsonIgnore get() = hendelsestype == Type.OPPGAVE_FERDIGSTILT
        val isFeilregistrert: Boolean @JsonIgnore get() = hendelsestype == Type.OPPGAVE_FEILREGISTRERT

        enum class Type {
            OPPGAVE_OPPRETTET,
            OPPGAVE_ENDRET,
            OPPGAVE_FERDIGSTILT,
            OPPGAVE_FEILREGISTRERT,
        }
    }

    data class UtførtAv(
        @JsonAlias("ident", "navIdent")
        val id: UtførtAvId,
        @JsonAlias("enhetsnr")
        val enhet: Enhetsnummer?,
    )

    data class Oppgave(
        val oppgaveId: String,
        val versjon: Int,
        @JsonAlias("tilordning")
        val fordeling: Fordeling?,
        val kategorisering: Kategorisering,
        val behandlingsperiode: Behandlingsperiode?,
        val bruker: Bruker?,
    ) {
        data class Fordeling(
            @JsonAlias("enhetsnr")
            val enhet: Enhetsnummer?,
            @JsonAlias("enhetsmappeId")
            val mappeId: String?,
            @JsonAlias("navIdent")
            val medarbeiderId: NavIdent?,
        )

        data class Kategorisering(
            val tema: Tema,
            val oppgavetype: Kodeverk<Oppgavetype>,
            val behandlingstema: String?,
            val behandlingstype: String?,
            val prioritet: Oppgaveprioritet,
        ) {
            val isTemaHjelpemidler: Boolean @JsonIgnore get() = tema == Tema.HJE

            val isOppgavetypeJournalføring: Boolean @JsonIgnore get() = oppgavetype == Oppgavetype.JOURNALFØRING
            val isOppgavetypeBehandleSak: Boolean @JsonIgnore get() = oppgavetype == Oppgavetype.BEHANDLE_SAK
            val isOppgavetypeGodkjenneVedtak: Boolean @JsonIgnore get() = oppgavetype == Oppgavetype.GODKJENNE_VEDTAK
            val isOppgavetypeBehandleUnderkjentVedtak: Boolean @JsonIgnore get() = oppgavetype == Oppgavetype.BEHANDLE_UNDERKJENT_VEDTAK

            val isOppgavetypeHotsak: Boolean @JsonIgnore get() = oppgavetype in OPPGAVETYPER_HOTSAK

            internal companion object {
                val OPPGAVETYPER_HOTSAK: Set<Oppgavetype> = enumSetOf(
                    Oppgavetype.JOURNALFØRING,
                    Oppgavetype.BEHANDLE_SAK,
                    Oppgavetype.GODKJENNE_VEDTAK,
                    Oppgavetype.BEHANDLE_UNDERKJENT_VEDTAK,
                )
            }
        }

        data class Behandlingsperiode(
            val aktiv: LocalDate,
            val frist: LocalDate?,
        ) {
            val range: LocalDateRange @JsonIgnore get() = LocalDateRange.of(aktiv, frist ?: LocalDate.MAX)
        }

        data class Bruker(
            val ident: String,
            val identType: IdentType,
        ) {
            val brukerId: BrukerId?
                @JsonIgnore get() = when (identType) {
                    IdentType.FOLKEREGISTERIDENT -> Fødselsnummer(ident)
                    IdentType.NPID -> NPID(ident)
                    IdentType.ORGNR -> Organisasjonsnummer(ident)
                    IdentType.SAMHANDLERNR -> Samhandlernummer(ident)
                }

            enum class IdentType {
                FOLKEREGISTERIDENT,
                NPID,
                ORGNR,
                SAMHANDLERNR,
            }
        }
    }
}
