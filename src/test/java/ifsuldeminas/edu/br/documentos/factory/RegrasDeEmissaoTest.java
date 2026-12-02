package ifsuldeminas.edu.br.documentos.factory;

import ifsuldeminas.edu.br.documentos.domain.Finalidade;
import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.Prioridade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegrasDeEmissaoTest {

    @Test
    void prazoContaSoDiasUteis() {
        LocalDate quarta = LocalDate.of(2026, 11, 25);
        assertEquals(quarta, Prazos.adicionarDiasUteis(quarta, 0));
        assertEquals(LocalDate.of(2026, 12, 1), Prazos.adicionarDiasUteis(LocalDate.of(2026, 11, 27), 2));
        assertEquals(LocalDate.of(2026, 12, 2), Prazos.adicionarDiasUteis(quarta, 5));
        assertEquals(LocalDate.of(2026, 12, 9), Prazos.adicionarDiasUteis(quarta, 10));
        assertEquals(LocalDate.of(2026, 11, 30), Prazos.adicionarDiasUteis(LocalDate.of(2026, 11, 28), 1));
    }

    @Test
    void codigoTemFormatoEAceitaVariacoes() {
        String codigo = CodigoAutenticacao.gerar();
        assertEquals(12, codigo.length());
        assertEquals(codigo, CodigoAutenticacao.normalizar(codigo));
        assertEquals("ABCD-2345-EFGH", CodigoAutenticacao.formatar("ABCD2345EFGH"));
        assertEquals("ABCD2345EFGH", CodigoAutenticacao.normalizar("abcd-2345-efgh"));
        assertNull(CodigoAutenticacao.normalizar("ABC"));
        assertNull(CodigoAutenticacao.normalizar("ABCD0000EFGH"));
        assertNull(CodigoAutenticacao.normalizar(null));
    }

    @Test
    void prioridadeDaFila() {
        assertEquals(Prioridade.NORMAL,
                PrioridadeCalculadora.calcular(ModoEmissao.IMEDIATA, Finalidade.EMPRESA_ESTAGIO_TRABALHO, "urgente"));
        assertEquals(Prioridade.ALTA,
                PrioridadeCalculadora.calcular(ModoEmissao.MANUAL, Finalidade.EMPRESA_ESTAGIO_TRABALHO, null));
        assertEquals(Prioridade.ALTA,
                PrioridadeCalculadora.calcular(ModoEmissao.MANUAL, Finalidade.USO_PESSOAL, "É URGENTE, por favor"));
        assertEquals(Prioridade.MEDIA,
                PrioridadeCalculadora.calcular(ModoEmissao.MANUAL, Finalidade.OUTRA_INSTITUICAO, null));
        assertEquals(Prioridade.NORMAL,
                PrioridadeCalculadora.calcular(ModoEmissao.MANUAL, Finalidade.USO_PESSOAL, "preciso após a prova"));
        assertEquals(Prioridade.MEDIA,
                PrioridadeCalculadora.calcular(ModoEmissao.MANUAL, Finalidade.USO_PESSOAL, "inscrição na pós-graduação"));
    }

    @Test
    void mascarasEscondemDadosPessoais() {
        assertEquals("Mariana S. M.", Mascaras.nome("Mariana Souza Mendes"));
        assertEquals("Ana P. L.", Mascaras.nome("Ana Paula de Lima"));
        assertEquals("********088", Mascaras.matricula("20241940088"));
        assertEquals("***", Mascaras.matricula("12"));
        assertTrue(Mascaras.nome(null).isEmpty());
    }
}
