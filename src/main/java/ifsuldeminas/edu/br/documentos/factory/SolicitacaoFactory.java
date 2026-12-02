package ifsuldeminas.edu.br.documentos.factory;

import ifsuldeminas.edu.br.documentos.domain.Finalidade;
import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.Prioridade;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.TipoDocumento;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Monta o pedido já com prioridade e prazo calculados. */
@Component
public class SolicitacaoFactory {
    private final Clock clock;

    public SolicitacaoFactory(Clock clock) {
        this.clock = clock;
    }

    public Solicitacao criar(UUID solicitanteId, String nome, String cpf, RegistroAcademico registro,
                             TipoDocumento tipo, Finalidade finalidade, String observacoes) {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        LocalDate hoje = agora.toLocalDate();
        String obs = (observacoes == null || observacoes.isBlank()) ? null : observacoes.trim();
        Prioridade prioridade = PrioridadeCalculadora.calcular(tipo.modo(), finalidade, obs);
        LocalDate prazo = tipo.modo() == ModoEmissao.IMEDIATA
                ? null
                : Prazos.adicionarDiasUteis(hoje, tipo.prazoDiasUteis());
        return new Solicitacao(solicitanteId, nome, cpf, registro, tipo, finalidade, obs, prioridade, prazo, agora);
    }
}
