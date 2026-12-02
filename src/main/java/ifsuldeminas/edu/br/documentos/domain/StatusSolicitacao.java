package ifsuldeminas.edu.br.documentos.domain;

import java.util.List;

public enum StatusSolicitacao {
    AGUARDANDO_VALIDACAO("Aguardando validação", 3),
    EM_ANALISE("Em análise na secretaria", 4),
    CORRECAO_SOLICITADA("Correção solicitada", 3),
    FINALIZADA("Finalizada", 7);

    /** Status que ainda estão na fila da secretaria. */
    public static final List<StatusSolicitacao> PENDENTES =
            List.of(AGUARDANDO_VALIDACAO, EM_ANALISE, CORRECAO_SOLICITADA);

    private final String rotulo;
    private final int etapa;

    StatusSolicitacao(String rotulo, int etapa) {
        this.rotulo = rotulo;
        this.etapa = etapa;
    }

    public String rotulo() { return rotulo; }

    /** Etapa (1 a 7) do fluxo de atendimento digital exibido no front. */
    public int etapa() { return etapa; }
}
