package io.github.sansscript.dexhere;

import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses only the labeled Wireless debugging pairing dialog, never arbitrary Settings text. */
final class PairingDetailsParser {
    private static final Pattern HOST_PORT = Pattern.compile("\\b([0-9]{1,3}(?:\\.[0-9]{1,3}){3}):([0-9]{1,5})\\b");
    private static final Pattern CODE = Pattern.compile("[0-9]{6}");
    private static final String[] DIALOG_TITLES = {"pair with device", "pair device with pairing code",
            "parear dispositivo", "parear o dispositivo", "parear com dispositivo", "parear com o dispositivo",
            "emparelhar dispositivo", "emparelhar o dispositivo", "emparelhar com dispositivo", "emparelhar com o dispositivo"};
    private static final String[] CODE_LABELS = {"wi-fi pairing code", "codigo de pareamento wi-fi",
            "codigo de emparelhamento wi-fi", "codigo de pareamento do wi-fi", "codigo de emparelhamento do wi-fi",
            "codigo de pareamento por wi-fi", "codigo de emparelhamento por wi-fi"};
    private static final String[] ADDRESS_LABELS = {"ip address & port", "ip address and port",
            "endereco ip e porta", "endereco ip & porta", "endereco ip/porta"};

    private PairingDetailsParser() {}

    static Details parse(List<String> texts) {
        if (texts == null || texts.isEmpty()) return null;
        // Settings varies accents, spacing and hyphen characters across Android builds.
        String pageText = normalize(String.join(" ", texts));
        if (!containsAny(pageText, DIALOG_TITLES) || !containsAny(pageText, CODE_LABELS)
                || !containsAny(pageText, ADDRESS_LABELS)) return null;

        String host = null;
        int port = -1;
        String code = null;
        for (String text : texts) {
            if (text == null) continue;
            Matcher address = HOST_PORT.matcher(text);
            if (host == null && address.find() && validAddress(address.group(1), address.group(2))) {
                host = address.group(1);
                port = Integer.parseInt(address.group(2));
            }
            String candidate = text.trim();
            if (code == null && CODE.matcher(candidate).matches()) code = candidate;
            if (code == null) {
                String normalized = normalize(candidate);
                for (String label : CODE_LABELS) {
                    if (!normalized.startsWith(label)) continue;
                    String value = normalized.substring(label.length()).trim();
                    if (value.startsWith(":") || value.startsWith("=")) value = value.substring(1).trim();
                    if (CODE.matcher(value).matches()) code = value;
                }
            }
        }
        return host == null || port < 1 || code == null ? null : new Details(host, port, code);
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replace('\u2011', '-')
                .replace('\u2010', '-')
                .replace('\u00a0', ' ')
                .replaceAll("\\s+", " ");
    }

    private static boolean validAddress(String host, String portText) {
        try {
            int port = Integer.parseInt(portText);
            return isValidHostPort(host, port);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean isValidHostPort(String host, int port) {
        if (host == null || port < 1 || port > 65535) return false;
        String[] octets = host.split("\\.");
        if (octets.length != 4) return false;
        for (String octet : octets) {
            if (!octet.matches("[0-9]{1,3}")) return false;
            try {
                int value = Integer.parseInt(octet);
                if (value < 0 || value > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsAny(String value, String[] phrases) {
        for (String phrase : phrases) if (value.contains(phrase)) return true;
        return false;
    }

    static final class Details {
        final String host;
        final int port;
        final String code;

        Details(String host, int port, String code) {
            this.host = host;
            this.port = port;
            this.code = code;
        }
    }
}
