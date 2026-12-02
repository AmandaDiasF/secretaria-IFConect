package ifsuldeminas.edu.br.documentos.service;

import ifsuldeminas.edu.br.documentos.domain.HistoricoStatus;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import ifsuldeminas.edu.br.documentos.factory.CodigoAutenticacao;
import ifsuldeminas.edu.br.documentos.repository.HistoricoStatusRepository;
import ifsuldeminas.edu.br.documentos.repository.SolicitacaoRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.OffsetDateTime;

/** Pedaços comuns ao pedido do aluno e ao atendimento da secretaria. */
@Component
class EmissaoSupport {
    private final HistoricoStatusRepository historico;
    private final SolicitacaoRepository solicitacoes;
    private final Clock clock;

    EmissaoSupport(HistoricoStatusRepository historico, SolicitacaoRepository solicitacoes, Clock clock) {
        this.historico = historico;
        this.solicitacoes = solicitacoes;
        this.clock = clock;
    }

    void registrarHistorico(Solicitacao s, StatusSolicitacao de, String autor, String observacao) {
        historico.save(new HistoricoStatus(s.getId(), de, s.getStatus(), autor, observacao, OffsetDateTime.now(clock)));
    }

    String gerarCodigoUnico() {
        String codigo;
        do {
            codigo = CodigoAutenticacao.gerar();
        } while (solicitacoes.existsByCodigoAutenticacao(codigo));
        return codigo;
    }
}
