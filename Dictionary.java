import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class Dictionary {
    public record Entry(String source, String translation, Pattern pattern) {}
    private final List<Entry> entries;

    private Dictionary(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public static Dictionary load(Path path)
            throws FileReadException, InvalidFileFormatException {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException | SecurityException e) {
            throw new FileReadException("Не удалось прочитать файл: " + path, e);
        }

        List<Entry> entries = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            // Поддержка UTF-8 BOM в начале файла.
            if (i == 0 && line.startsWith("\uFEFF")) line = line.substring(1);
            if (line.isBlank()) continue;
            String[] parts = line.split("\\|", -1);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new InvalidFileFormatException("Строка " + (i + 1)
                        + ": ожидается формат «слово или выражение | перевод».");
            }
            String source = parts[0].strip();
            String translation = parts[1].strip();
            String key = source.toLowerCase(Locale.ROOT).replaceAll("(?U)\\s+", " ");
            if (!seen.add(key)) {
                throw new InvalidFileFormatException("Строка " + (i + 1)
                        + ": повторяющееся выражение: " + source);
            }
            // Экранируем текст словаря, разрешая разные пробельные разделители.
            String regex = String.join("(?U)\\s+", java.util.Arrays.stream(source.split("(?U)\\s+"))
                    .map(Pattern::quote).toList());
            // Не заменяем части слов (например, look внутри outlook).
            if (isWord(source.codePointAt(0))) regex = "(?<![\\p{L}\\p{M}\\p{N}_])" + regex;
            if (isWord(source.codePointBefore(source.length()))) regex += "(?![\\p{L}\\p{M}\\p{N}_])";
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            entries.add(new Entry(source, translation, pattern));
        }
        if (entries.isEmpty()) throw new InvalidFileFormatException("Словарь пуст.");
        // При совпадении выбираем выражение с максимальной длиной левой части.
        entries.sort(Comparator.comparingInt((Entry e) -> e.source().length()).reversed());
        return new Dictionary(entries);
    }

    private static boolean isWord(int c) {
        int type = Character.getType(c);
        return Character.isLetterOrDigit(c) || c == '_' || type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK || type == Character.ENCLOSING_MARK;
    }
}
