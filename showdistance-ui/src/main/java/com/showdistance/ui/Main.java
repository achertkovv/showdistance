package com.showdistance.ui;

import com.showdistance.core.distance.DistanceStrategy;
import com.showdistance.core.distance.HaversineDistanceStrategy;
import com.showdistance.core.distance.Spatial4jDistanceStrategy;
import com.showdistance.core.exception.ShowDistanceException;
import com.showdistance.core.io.CsvFileUtils;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;
import com.showdistance.core.service.DistanceService;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

@Slf4j
public class Main {

    /** Текущая стратегия. Меняется через пункт меню «Выбрать стратегию». */
    private static DistanceStrategy currentStrategy = new HaversineDistanceStrategy();

    public static void main(String[] args) {
        log.info("Запуск ShowDistance");

        // Сервис создаётся из текущей стратегии; при смене стратегии —
        // пересоздаётся (DistanceService — record, менять поля нельзя).
        DistanceService service = new DistanceService(currentStrategy);
        CsvFileUtils csv = new CsvFileUtils();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();

                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> runDemo(service);
                        case "2" -> runFromFiles(service, csv, scanner);
                        case "3" -> appendDemo(csv, scanner);
                        case "4" -> replaceDemo(csv, scanner);
                        case "5" -> {
                            DistanceStrategy newStrategy = chooseStrategy(scanner);
                            if (newStrategy != null) {
                                currentStrategy = newStrategy;
                                service = new DistanceService(currentStrategy);
                                System.out.println("Стратегия изменена на: "
                                        + currentStrategy.getClass().getSimpleName());
                            }
                        }
                        case "6" -> { log.info("Завершение работы"); return; }
                        default  -> System.out.println("Неверный выбор.");
                    }
                } catch (ShowDistanceException e) {
                    log.error("Ошибка выполнения действия: {}", e.getMessage(), e);
                    System.out.println("Ошибка: " + e.getMessage());
                } catch (Exception e) {
                    log.error("Непредвиденная ошибка", e);
                    System.out.println("Непредвиденная ошибка: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== ShowDistance ===");
        System.out.println("Текущая стратегия: " + currentStrategy.getClass().getSimpleName());
        System.out.println("1. Демо-расчёт");
        System.out.println("2. Расчёт из CSV-файлов");
        System.out.println("3. Добавить центр в CSV (appendSourceData)");
        System.out.println("4. Перезаписать CSV списком (replaceSourceData)");
        System.out.println("5. Выбрать стратегию расчёта");
        System.out.println("6. Выход");
        System.out.print("Выберите действие: ");
    }

    /**
     * Показывает меню и возвращает выбранную стратегию.
     * Возвращает null, если пользователь ввёл что-то не то — тогда
     * вызывающий код оставит прежнюю стратегию.
     */
    private static DistanceStrategy chooseStrategy(Scanner scanner) {
        System.out.println("\n--- Выбор стратегии ---");
        System.out.println("1. Haversine (собственная реализация)");
        System.out.println("2. Spatial4j Haversine (через библиотеку)");
        System.out.print("Ваш выбор: ");

        String s = scanner.nextLine().trim();
        return switch (s) {
            case "1" -> new HaversineDistanceStrategy();
            case "2" -> new Spatial4jDistanceStrategy();
            default -> {
                System.out.println("Неверный выбор — оставляю текущую стратегию.");
                yield null;
            }
        };
    }

    private static void runDemo(DistanceService service) {
        CommunicationCenter msk = new CommunicationCenter(
                "УС-Москва", new GeoPoint(55.7558, 37.6173),
                "Московская", new GeoPoint(55.7558, 37.6173),
                null, null, "MSK-001");

        CommunicationCenter spb = new CommunicationCenter(
                "УС-СПб", new GeoPoint(59.9343, 30.3351),
                "Ленинградская", new GeoPoint(59.9343, 30.3351),
                null, null, "SPB-001");

        List<DistanceResult> results = service.calculateBetween(
                List.of(msk), List.of(spb));

        results.forEach(r -> System.out.printf("%s → %s : %.2f км (%s, %s)%n",
                r.nameOne(), r.nameTwo(),
                r.kilometers(), r.zoneCode(), r.zoneKm()));
    }

    private static void runFromFiles(DistanceService service,
                                     CsvFileUtils csv,
                                     Scanner scanner) {
        System.out.print("Путь к первому CSV: ");
        Path file1 = Path.of(scanner.nextLine().trim());
        System.out.print("Путь ко второму CSV: ");
        Path file2 = Path.of(scanner.nextLine().trim());
        System.out.print("Куда сохранить результат: ");
        Path out = Path.of(scanner.nextLine().trim());

        List<CommunicationCenter> first = csv.readSourceData(file1);
        List<CommunicationCenter> second = csv.readSourceData(file2);

        List<DistanceResult> results = service.calculateBetween(first, second);
        csv.saveData(out, results, false);
        System.out.println("Готово. Результатов: " + results.size());
    }

    private static void appendDemo(CsvFileUtils csv, Scanner scanner) {
        System.out.print("Путь к CSV, в который добавить строку: ");
        Path file = Path.of(scanner.nextLine().trim());

        System.out.print("Название центра: ");
        String name = scanner.nextLine().trim();
        System.out.print("Широта: ");
        double lat = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Долгота: ");
        double lon = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Область: ");
        String region = scanner.nextLine().trim();
        System.out.print("Код: ");
        String code = scanner.nextLine().trim();

        CommunicationCenter cc = new CommunicationCenter(
                name, new GeoPoint(lat, lon),
                region, new GeoPoint(lat, lon),
                null, null, code);

        boolean added = csv.appendSourceData(file, cc);
        System.out.println(added ? "Строка добавлена." : "Такая строка уже есть в файле.");
    }

    private static void replaceDemo(CsvFileUtils csv, Scanner scanner) {
        System.out.print("Путь к CSV, который перезаписать: ");
        Path file = Path.of(scanner.nextLine().trim());

        CommunicationCenter a = new CommunicationCenter(
                "УС-Демо-А", new GeoPoint(55.7558, 37.6173),
                "Московская", new GeoPoint(55.7558, 37.6173),
                null, null, "DEMO-A");
        CommunicationCenter b = new CommunicationCenter(
                "УС-Демо-Б", new GeoPoint(59.9343, 30.3351),
                "Ленинградская", new GeoPoint(59.9343, 30.3351),
                null, null, "DEMO-B");

        csv.replaceSourceData(file, List.of(a, b));
        System.out.println("Файл перезаписан двумя демо-центрами.");
    }
}