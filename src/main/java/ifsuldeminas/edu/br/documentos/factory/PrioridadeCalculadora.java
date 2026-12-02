package ifsuldeminas.edu.br.documentos.factory;

import ifsuldeminas.edu.br.documentos.domain.Finalidade;
import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.Prioridade;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Prioridade na fila da secretaria (mesma ideia do protótipo do front). */
public final class PrioridadeCalculadora {
    private static final Set<String> PALAVRAS_ALTA = Set.of("urgente", "prazo", "estágio", "estagio");
    private static final Set<String> PALAVRAS_MEDIA = Set.of("transferência", "transferencia", "pós");

    private PrioridadeCalculadora() {
    }

    public static Prioridade calcular(ModoEmissao modo, Finalidade finalidade, String observacoes) {
        if (modo == ModoEmissao.IMEDIATA) {
            return Prioridade.NORMAL;
        }
        Set<String> palavras = palavras(observacoes);
        if (finalidade == Finalidade.EMPRESA_ESTAGIO_TRABALHO || contem(palavras, PALAVRAS_ALTA)) {
            return Prioridade.ALTA;
        }
        if (finalidade == Finalidade.OUTRA_INSTITUICAO || contem(palavras, PALAVRAS_MEDIA)) {
            return Prioridade.MEDIA;
        }
        return Prioridade.NORMAL;
    }

    /** Compara palavras inteiras (assim "após" não conta como "pós"). */
    private static Set<String> palavras(String texto) {
        if (texto == null) return Set.of();
        return Arrays.stream(texto.toLowerCase().split("[^\\p{L}]+"))
                .filter(p -> !p.isEmpty())
                .collect(Collectors.toSet());
    }

    private static boolean contem(Set<String> palavras, Set<String> procuradas) {
        return procuradas.stream().anyMatch(palavras::contains);
    }
}
