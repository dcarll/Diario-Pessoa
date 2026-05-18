package com.diariopessoal.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final String DATE_FORMAT     = "dd/MM/yyyy";
    private static final String TIME_FORMAT     = "HH:mm";
    private static final String DATETIME_FORMAT = "dd/MM/yyyy HH:mm";

    public static String today() {
        return new SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(new Date());
    }

    public static String now() {
        return new SimpleDateFormat(TIME_FORMAT, Locale.getDefault()).format(new Date());
    }

    public static String formatDate(Calendar cal) {
        return new SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String formatTime(Calendar cal) {
        return new SimpleDateFormat(TIME_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    /**
     * Converte data e hora em milissegundos para agendamento de alarme.
     * @param date dd/MM/yyyy
     * @param time HH:mm
     * @param offsetMinutes minutos a subtrair (lembrete antecipado)
     */
    public static long toMillis(String date, String time, int offsetMinutes) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault());
            Date d = fmt.parse(date + " " + time);
            if (d == null) return -1;
            return d.getTime() - (offsetMinutes * 60 * 1000L);
        } catch (ParseException e) {
            return -1;
        }
    }

    public static String getMonthName(int month) {
        String[] months = {"Janeiro","Fevereiro","Março","Abril","Maio","Junho",
                           "Julho","Agosto","Setembro","Outubro","Novembro","Dezembro"};
        return months[Math.max(0, Math.min(11, month))];
    }

    public static String getDayOfWeek(Calendar cal) {
        String[] days = {"Domingo","Segunda","Terça","Quarta","Quinta","Sexta","Sábado"};
        return days[cal.get(Calendar.DAY_OF_WEEK) - 1];
    }
}
