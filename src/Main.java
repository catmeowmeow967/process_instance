import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

class ProcessManager {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Информационные сообщения, подсказка пользователю
        System.out.println("Для запуска процессов можно вводить:");
        System.out.println("Блокнот: notepad.exe");
        System.out.println("Paint: mspaint.exe");
        System.out.println("Командная строка: cmd.exe");

        // Массив для хранения названий/путей запускаемых процессов
        String[] processNames = new String[3];

        // Ввод имен или путей к процессам пользователем
        for (int i = 0; i < 3; i++) {
            System.out.print("Введите имя процесса или полный путь к процессу №" + (i + 1) + ": ");
            processNames[i] = scanner.nextLine().trim();
        }

        // Перебираем каждый процесс и запускаем его
        for (String processName : processNames) {
            Process process = startProcess(processName);
            if (process == null) {
                System.out.println("Не удалось запустить процесс: " + processName);
                continue; // если процесс не запущен — переходим к следующему
            }

            System.out.println("Процесс " + processName + " запущен.");
            long pid = process.pid(); // получаем PID (идентификатор процесса)
            System.out.println("Имя процесса: " + processName);
            System.out.println("PID: " + pid);

            // Спрашиваем пользователя, хочет ли он завершить процесс
            System.out.print("Завершить процесс " + processName + " д/н? ");
            String answer = scanner.nextLine().trim().toLowerCase();

            if (answer.equals("д")) {
                try {
                    // Ждем завершения процесса в течение 5 секунд
                    if (!process.waitFor(5, TimeUnit.SECONDS)) {
                        // Если процесс не завершился — пытаемся принудительно завершить
                        process.destroyForcibly();
                        // Ждем еще 5 секунд
                        if (!process.waitFor(5, TimeUnit.SECONDS)) {
                            System.out.println("Не удалось принудительно завершить процесс " + processName);
                        }
                    }
                    System.out.println("Процесс " + processName + " завершён.");
                } catch (InterruptedException e) {
                    System.out.println("Ошибка при завершении процесса " + processName);
                    e.printStackTrace();
                }
            } else {
                System.out.println("Процесс " + processName + " не был завершён.");
            }
            System.out.println(); // пустая строка для разделения вывода
        }

        scanner.close(); // закрываем scanner для освобождения ресурсов
    }

// Метод для запуска процесса по имени или пути
    private static Process startProcess(String processName) {
        try {
            if (processName.equalsIgnoreCase("cmd.exe")) {
                // Если запускаем cmd.exe — добавляем ключ /k, чтобы окно консоли оставалось открытым
                return new ProcessBuilder("cmd.exe", "/k").start();
            } else if (processName.contains(" ")) {
                // Если в имени/пути есть пробелы — запускаем через cmd /c и оборачиваем в кавычки,
                // чтобы Windows корректно интерпретировала путь
                return new ProcessBuilder("cmd.exe", "/c", "\"" + processName + "\"").start();
            } else {
                // Простой запуск процесса по имени или пути без пробелов
                return new ProcessBuilder(processName).start();
            }
        } catch (IOException e) {
            // При ошибке запуска выводим сообщение и стек ошибки
            System.out.println("Ошибка при запуске процесса: " + processName);
            e.printStackTrace();
            return null;
        }
    }
}
