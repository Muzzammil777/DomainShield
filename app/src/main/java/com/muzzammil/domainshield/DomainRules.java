package com.muzzammil.domainshield;

import java.net.IDN;
import java.net.URI;
import java.util.Locale;
import java.util.Set;

public final class DomainRules {
    private DomainRules() {}
    public static String normalize(String input) {
        if (input == null) throw new IllegalArgumentException("Enter a website domain.");
        String value = input.trim();
        if (value.startsWith("*.")) value = value.substring(2);
        try {
            URI parsed = new URI(value.contains("://") ? value : "https://" + value);
            String host = parsed.getHost();
            if (host == null) {
                String authority = parsed.getRawAuthority();
                if (authority == null || authority.contains("@") || authority.contains(":") || authority.contains("%"))
                    throw new Exception();
                host = authority;
            }
            if (parsed.getRawUserInfo() != null ||
                !("https".equalsIgnoreCase(parsed.getScheme()) || "http".equalsIgnoreCase(parsed.getScheme())))
                throw new Exception();
            host = host.toLowerCase(Locale.ROOT).replaceAll("\\.+$", "");
            host = IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES).toLowerCase(Locale.ROOT);
            if (host.length() > 253 || host.indexOf('.') < 1 || host.matches("[0-9.]+")) throw new Exception();
            for (String label : host.split("\\.", -1)) {
                if (label.length() < 1 || label.length() > 63 || !label.matches("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?"))
                    throw new Exception();
            }
            return host;
        } catch(Exception e) {
            throw new IllegalArgumentException("Enter a valid domain, e.g. example.com");
        }
    }
    public static boolean blocked(String domain, Set<String> rules) {
        String current = domain.toLowerCase(Locale.ROOT);
        while (current.endsWith(".")) current = current.substring(0, current.length()-1);
        while (!current.isEmpty()) {
            if (rules.contains(current)) return true;
            int dot = current.indexOf('.');
            if (dot < 0) break;
            current = current.substring(dot + 1);
        }
        return false;
    }
}
