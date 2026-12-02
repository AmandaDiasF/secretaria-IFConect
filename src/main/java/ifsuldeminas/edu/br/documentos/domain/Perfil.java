package ifsuldeminas.edu.br.documentos.domain;

/** Perfis do IFSISTEM (claim "perfil" do token do auth). */
public enum Perfil {
    ALUNO, PROFESSOR, SERVIDOR, ADMINISTRADOR;

    public static Perfil deClaim(String valor) {
        if (valor == null) return null;
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Quem atende na secretaria. */
    public boolean atendeSecretaria() {
        return this == SERVIDOR || this == ADMINISTRADOR;
    }
}
