package com.lbs.oraclechat.ui.chat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ChatDateUtils {

    private static final SimpleDateFormat API_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private static final SimpleDateFormat DISPLAY_FORMAT = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());

    private ChatDateUtils() {
    }

    public static String formatarMensagem(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "";
        }

        try {
            Date date = API_FORMAT.parse(valor.trim());
            if (date == null) {
                return valor;
            }
            return DISPLAY_FORMAT.format(date);
        } catch (ParseException ignored) {
            return valor;
        }
    }
}
