package ifsuldeminas.edu.br.documentos.factory;

import java.util.Set;

/** Máscaras para a validação pública (qualquer pessoa com o código vê só o essencial). */
public final class Mascaras {
    private static final Set<String> LIGACOES = Set.of("de", "da", "do", "das", "dos", "e");

    private Mascaras() {
    }

    /** "Mariana Souza Mendes" vira "Mariana S. M." */
    public static String nome(String nome) {
        if (nome == null || nome.isBlank()) return "";
        String[] partes = nome.trim().split("\\s+");
        StringBuilder sb = new StringBuilder(partes[0]);
        for (int i = 1; i < partes.length; i++) {
            if (LIGACOES.contains(partes[i].toLowerCase())) continue;
            sb.append(' ').append(Character.toUpperCase(partes[i].charAt(0))).append('.');
        }
        return sb.toString();
    }

    /** Mostra só os 3 últimos caracteres. */
    public static String matricula(String matricula) {
        if (matricula == null || matricula.isBlank()) return "";
        if (matricula.length() <= 3) return "***";
        return "*".repeat(matricula.length() - 3) + matricula.substring(matricula.length() - 3);
    }
}
