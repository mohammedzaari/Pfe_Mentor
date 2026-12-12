package ma.zaari.med.rag.services;

import java.util.Locale;
import java.util.regex.Pattern;

/** Reconnaît les erreurs de quota ou de surcharge temporaire renvoyées par les API cloud (Gemini, etc.). */
public final class AiErrors {

    /** Codes HTTP isolés (\b) pour ne pas confondre avec un nom de fichier ou un identifiant contenant "429". */
    private static final Pattern HTTP_CODE = Pattern.compile("\\b(429|503)\\b");

    private AiErrors() {
    }

    /** true si l'erreur, ou l'une de ses causes, ressemble à un 429 (quota) ou à une surcharge passagère (503). */
    public static boolean isQuotaOrOverload(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            String m = String.valueOf(t.getMessage()).toLowerCase(Locale.ROOT);
            if (HTTP_CODE.matcher(m).find() || m.contains("resource_exhausted") || m.contains("quota")
                    || m.contains("rate limit") || m.contains("overloaded")
                    || m.contains("service unavailable")) {
                return true;
            }
        }
        return false;
    }
}
