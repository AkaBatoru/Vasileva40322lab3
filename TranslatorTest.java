import java.nio.file.Files;
import java.nio.file.Path;

public class TranslatorTest {
    private static int passed;
    private static void check(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected: " + expected + "; actual: " + actual);
        passed++;
    }
    public static void main(String[] args) throws Exception {
        Translator t = new Translator(Dictionary.load(Path.of("dictionary.txt")));
        check("dog смотреть to the window, dog ожидать", t.translate("dog look to the window, dog look forward"));
        check("ожидать! привет, кот.", t.translate("LOOK FORWARD! Hello, CAT."));
        check("outlook catalog dog", t.translate("outlook catalog dog"));
        check("ожидать", t.translate("look   forward"));
        check("", t.translate(""));
        check("  привет,  кот!  ", t.translate("  hello,  cat!  "));
        Path temp = Files.createTempDirectory("translator-test");
        Path invalid = temp.resolve("invalid.txt");
        try {
            for (String content : new String[]{"look смотреть", "look |", "| смотреть", "look | смотреть | extra", "look | смотреть\nLOOK | другое", ""}) {
                Files.writeString(invalid, content);
                try { Dictionary.load(invalid); throw new AssertionError("Invalid format accepted"); }
                catch (InvalidFileFormatException expected) { passed++; }
            }
            try { Dictionary.load(temp.resolve("missing.txt")); throw new AssertionError("Missing file accepted"); }
            catch (FileReadException expected) { passed++; }
            try { Dictionary.load(temp); throw new AssertionError("Directory accepted"); }
            catch (FileReadException expected) { passed++; }
        } finally {
            Files.deleteIfExists(invalid);
            Files.deleteIfExists(temp);
        }
        System.out.println("Tests passed: " + passed);
    }
}
