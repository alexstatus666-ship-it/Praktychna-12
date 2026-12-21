import java.io.BufferedReader;
import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

public class Main {
    private static final File file = new File("text.txt");
    private static final BufferedReader input = new BufferedReader(
            new InputStreamReader(System.in, StandardCharsets.UTF_8));

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("=== Текстовий редактор | text.txt ===");
        while (true) {
            try {
                String choice = menu();
                switch (choice) {
                    case "1": writeLine(); break;
                    case "2": readFile(); break;
                    case "0": exitEditor(); return;
                    default: System.out.println("Помилка: оберіть 1, 2 або 0.");
                }
            } catch (EOFException e) {
                System.out.println("\nВведення завершено.");
                return;
            } catch (FileNotFoundException e) {
                System.out.println("Не вдалося відкрити text.txt. Перевірте шлях і права доступу.");
            } catch (SecurityException e) {
                System.out.println("Доступ до файлу заборонено.");
            } catch (IOException e) {
                System.out.println("Помилка роботи з файлом: " + e.getMessage());
            }
        }
    }

    private static String menu() throws EOFException {
        System.out.println("\n1 — Додати рядок   2 — Прочитати весь файл   0 — Вийти");
        return readInput("Ваш вибір: ").strip();
    }

    private static String readInput(String prompt) throws EOFException {
        System.out.print(prompt);
        String line;
        try {
            line = input.readLine();
        } catch (IOException e) {
            System.out.println("Помилка введення: " + e.getMessage());
            throw new EOFException();
        }
        if (line == null) {
            throw new EOFException();
        }
        return line;
    }

    // Файл, створений в іншому редакторі, може не мати переносу в кінці.
    private static boolean needsNewLine() throws IOException {
        if (file.length() == 0) {
            return false;
        }
        RandomAccessFile reader = new RandomAccessFile(file, "r");
        try {
            reader.seek(reader.length() - 1);
            int last = reader.read();
            return last != '\n' && last != '\r';
        } finally {
            reader.close();
        }
    }

    private static void writeLine() throws IOException {
        String line = readInput("Введіть рядок: ");
        boolean separate = needsNewLine();
        FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8, true);
        try {
            if (separate) {
                writer.write(System.lineSeparator());
            }
            writer.write(line);
            writer.write(System.lineSeparator());
        } finally {
            writer.close();
        }
        System.out.println("Рядок збережено.");
    }

    private static void readFile() throws IOException {
        if (!file.exists()) {
            System.out.println("Файл ще не створено. Додайте перший рядок.");
            return;
        }
        FileReader reader = new FileReader(file, StandardCharsets.UTF_8);
        try {
            char[] buffer = new char[1024];
            int count = reader.read(buffer);
            if (count == -1) {
                System.out.println("Файл порожній.");
                return;
            }
            System.out.println("--- Вміст text.txt ---");
            OutputStreamWriter output = new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
            while (count != -1) {
                output.write(buffer, 0, count);
                count = reader.read(buffer);
            }
            output.flush();
        } finally {
            reader.close();
        }
    }

    private static void exitEditor() {
        System.out.println("Роботу редактора завершено.");
    }
}
