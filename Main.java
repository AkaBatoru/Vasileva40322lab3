import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Практическая работа № 3. Программа-переводчик");
        Path path = Path.of(args.length > 0 ? args[0] : "dictionary.txt");
        try {
            Dictionary dictionary = Dictionary.load(path);
            Translator translator = new Translator(dictionary);
            System.out.println("Словарь загружен: " + dictionary.getEntries().size() + " записей.");
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.println("Введите текст для перевода (пустая строка — выход):");
                while (scanner.hasNextLine()) {
                    String text = scanner.nextLine();
                    if (text.isEmpty()) break;
                    System.out.println("Перевод: " + translator.translate(text));
                    System.out.println("Введите следующий текст (пустая строка — выход):");
                }
            }
        } catch (InvalidFileFormatException | FileReadException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
