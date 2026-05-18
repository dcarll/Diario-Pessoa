package com.diariopessoal.utils;

public class Constants {
    public static final String CHANNEL_ID   = "diario_lembretes";
    public static final String CHANNEL_NAME = "Lembretes";
    public static final String EXTRA_TITLE  = "notif_title";
    public static final String EXTRA_BODY   = "notif_body";
    public static final String EXTRA_ID     = "notif_id";

    // Prioridades
    public static final String PRIORITY_HIGH   = "Alta";
    public static final String PRIORITY_MEDIUM = "Média";
    public static final String PRIORITY_LOW    = "Baixa";

    // Repetições
    public static final String REPEAT_NONE    = "Nenhuma";
    public static final String REPEAT_DAILY   = "Diária";
    public static final String REPEAT_WEEKLY  = "Semanal";
    public static final String REPEAT_MONTHLY = "Mensal";

    // Reminder offset em minutos (-1 = sem lembrete)
    public static final int REMINDER_AT_TIME  = 0;
    public static final int REMINDER_5_MIN    = 5;
    public static final int REMINDER_15_MIN   = 15;
    public static final int REMINDER_1_HOUR   = 60;
}
