package ifsuldeminas.edu.br.documentos.factory;

import java.security.SecureRandom;

/**
 * Código impresso no documento e lido pelo QR Code. 12 caracteres de um alfabeto sem
 * letras ambíguas (sem 0/O, 1/I): cerca de 10^18 combinações, difícil de adivinhar.
 */
public final class CodigoAutenticacao {
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodigoAutenticacao() {
    }

    /** Gera um código novo, sem hífens (formato guardado no banco). */
    public static String gerar() {
        StringBuilder sb = new StringBuilder(TAMANHO);
        for (int i = 0; i < TAMANHO; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    /** Forma exibida ao usuário: XXXX-XXXX-XXXX. */
    public static String formatar(String codigo) {
        return codigo.substring(0, 4) + "-" + codigo.substring(4, 8) + "-" + codigo.substring(8, 12);
    }

    /** Aceita com ou sem hífens/espaços e em qualquer caixa. Devolve null se o formato for inválido. */
    public static String normalizar(String entrada) {
        if (entrada == null) return null;
        String limpo = entrada.toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (limpo.length() != TAMANHO) return null;
        for (int i = 0; i < limpo.length(); i++) {
            if (ALFABETO.indexOf(limpo.charAt(i)) < 0) return null;
        }
        return limpo;
    }
}
