import java.util.Objects;
import java.util.regex.Matcher;

public final class Translator {
    private final Dictionary dictionary;

    public Translator(Dictionary dictionary) {
        this.dictionary = Objects.requireNonNull(dictionary);
    }

    public String translate(String text) {
        Objects.requireNonNull(text);
        StringBuilder result = new StringBuilder();
        int position = 0;
        while (position < text.length()) {
            boolean found = false;
            for (Dictionary.Entry entry : dictionary.getEntries()) {
                Matcher matcher = entry.pattern().matcher(text);
                matcher.region(position, text.length());
                // Границы слов должны учитывать символы перед текущей позицией.
                matcher.useTransparentBounds(true);
                if (matcher.lookingAt()) {
                    result.append(entry.translation());
                    position = matcher.end();
                    found = true;
                    break;
                }
            }
            if (!found) {
                int c = text.codePointAt(position);
                result.appendCodePoint(c);
                position += Character.charCount(c);
            }
        }
        return result.toString();
    }
}
