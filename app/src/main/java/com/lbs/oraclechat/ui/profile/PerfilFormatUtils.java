package com.lbs.oraclechat.ui.profile;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class PerfilFormatUtils {

    private static final SimpleDateFormat DB_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat VIEW_DATE = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private PerfilFormatUtils() {
    }

    static String formatarData(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "";
        }

        try {
            Date date = DB_DATE.parse(valor.trim());
            return date == null ? valor : VIEW_DATE.format(date);
        } catch (ParseException ignored) {
            return valor;
        }
    }

    static String paraBanco(String valorView) {
        if (valorView == null || valorView.trim().isEmpty()) {
            return "";
        }

        try {
            Date date = VIEW_DATE.parse(valorView.trim());
            return date == null ? valorView : DB_DATE.format(date);
        } catch (ParseException ignored) {
            return valorView;
        }
    }

    static String generoExibicao(String generoBanco) {
        if (generoBanco == null) {
            return "";
        }

        String normalizado = generoBanco.trim().toLowerCase(Locale.ROOT);
        if (normalizado.equals("homem") || normalizado.equals("masculino")) {
            return "Masculino";
        }
        if (normalizado.equals("mulher") || normalizado.equals("feminino")) {
            return "Feminino";
        }
        if (normalizado.isEmpty()) {
            return "";
        }
        return "Outro";
    }

    static String generoBanco(String generoExibicao) {
        if (generoExibicao == null) {
            return "";
        }

        String normalizado = generoExibicao.trim().toLowerCase(Locale.ROOT);
        if (normalizado.equals("masculino")) {
            return "Homem";
        }
        if (normalizado.equals("feminino")) {
            return "Mulher";
        }
        return "Outro";
    }

    static String inicial(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "?";
        }
        return String.valueOf(Character.toUpperCase(nome.trim().charAt(0)));
    }
}
