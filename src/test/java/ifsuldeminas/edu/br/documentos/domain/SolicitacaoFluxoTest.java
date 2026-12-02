package ifsuldeminas.edu.br.documentos.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolicitacaoFluxoTest {
    private final OffsetDateTime agora = OffsetDateTime.parse("2026-11-25T10:00:00-03:00");
    private RegistroAcademico registro;

    @BeforeEach
    void preparar() {
        registro = new RegistroAcademico("11111111111");
        registro.atualizar("20241940088", "Sistemas de Informação", "6º período", "Matutino", "a@b.c",
                SituacaoAluno.CURSANDO, new BigDecimal("8.38"), 3025, 1840, List.of(), agora);
    }

    private Solicitacao nova(TipoDocumento tipo, Prioridade prioridade, LocalDate prazo) {
        return new Solicitacao(UUID.randomUUID(), "Mariana", "11111111111", registro, tipo,
                Finalidade.USO_PESSOAL, null, prioridade, prazo, agora);
    }

    @Test
    void documentoImediatoSaiFinalizadoComCodigo() {
        Solicitacao s = nova(TipoDocumento.DECLARACAO_MATRICULA, Prioridade.NORMAL, null);
        s.emitirAutomaticamente("ABCD2345EFGH", agora);
        assertEquals(StatusSolicitacao.FINALIZADA, s.getStatus());
        assertEquals(7, s.getEtapa());
        assertEquals("ABCD2345EFGH", s.getCodigoAutenticacao());
        assertNotNull(s.getEmitidoEm());
        assertThrows(TransicaoInvalidaException.class, () -> s.iniciarAnalise("Sec", agora));
    }

    @Test
    void documentoManualNaoEmiteSozinho() {
        Solicitacao s = nova(TipoDocumento.DECLARACAO_ESTAGIO, Prioridade.ALTA, LocalDate.of(2026, 12, 1));
        assertEquals(StatusSolicitacao.AGUARDANDO_VALIDACAO, s.getStatus());
        assertEquals("6º período", s.getPeriodo());
        assertThrows(TransicaoInvalidaException.class, () -> s.emitirAutomaticamente("X", agora));
        assertThrows(TransicaoInvalidaException.class, () -> s.emitir("Sec", "ABCD2345EFGH", agora));
    }

    @Test
    void fluxoCompletoComCorrecao() {
        Solicitacao s = nova(TipoDocumento.HISTORICO_FINAL, Prioridade.NORMAL, LocalDate.of(2026, 12, 2));
        s.iniciarAnalise("Secretaria", agora);
        assertEquals(StatusSolicitacao.EM_ANALISE, s.getStatus());
        assertThrows(RegraNegocioException.class, () -> s.pedirCorrecao("Sec", "  ", agora));
        s.pedirCorrecao("Secretaria", "Anexe o comprovante", agora);
        assertEquals(StatusSolicitacao.CORRECAO_SOLICITADA, s.getStatus());
        assertEquals("Anexe o comprovante", s.getMotivoCorrecao());
        s.iniciarAnalise("Secretaria", agora);
        assertNull(s.getMotivoCorrecao());
        s.emitir("Secretaria", "ZZZZ2345EFGH", agora);
        assertEquals(StatusSolicitacao.FINALIZADA, s.getStatus());
        assertFalse(s.atrasada(LocalDate.of(2026, 12, 10)));
    }

    @Test
    void atrasoDependeDoPrazo() {
        Solicitacao s = nova(TipoDocumento.HISTORICO_FINAL, Prioridade.NORMAL, LocalDate.of(2026, 12, 1));
        assertTrue(s.atrasada(LocalDate.of(2026, 12, 2)));
        assertFalse(s.atrasada(LocalDate.of(2026, 12, 1)));
    }
}
