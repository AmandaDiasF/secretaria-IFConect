package ifsuldeminas.edu.br.documentos.factory;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class Prazos {
    private Prazos() {
    }

    /** Soma dias úteis (segunda a sexta). Feriados ainda não são considerados. */
    public static LocalDate adicionarDiasUteis(LocalDate inicio, int dias) {
        LocalDate data = inicio;
        int restantes = dias;
        while (restantes > 0) {
            data = data.plusDays(1);
            DayOfWeek d = data.getDayOfWeek();
            if (d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY) {
                restantes--;
            }
        }
        return data;
    }
}
