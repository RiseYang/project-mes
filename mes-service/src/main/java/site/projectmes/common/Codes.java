package site.projectmes.common;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Codes {
    private static final Pattern SERIAL = Pattern.compile("^(\\d+)(.+)$");

    private Codes() {
    }

    /** 库里的流水号是四位序号接生产单号，例如 2946NO.455、0046NO.455。 */
    public static String normalizeSerial(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim();
        Matcher matcher = SERIAL.matcher(text);
        if (!matcher.matches()) {
            return text;
        }
        String seq = matcher.group(1);
        if (seq.length() > 4) {
            return text;
        }
        return "0".repeat(4 - seq.length()) + seq + matcher.group(2);
    }
}
