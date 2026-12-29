package com.showdistance.ui;

import com.showdistance.core.distance.DistanceStrategy;
import com.showdistance.core.distance.HaversineDistanceStrategy;
import com.showdistance.core.distance.Spatial4jDistanceStrategy;
import com.showdistance.core.exception.ShowDistanceException;
import com.showdistance.core.io.CsvFileUtils;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.repository.CommunicationCenterRepository;
import com.showdistance.core.repository.DistanceResultRepository;
import com.showdistance.core.repository.RepositoryFactory;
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

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();

                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> runDemo(service);
                        case "2" -> runFromFiles(service, scanner);
                        case "3" -> appendDemo(scanner);
                        case "4" -> replaceDemo(scanner);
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

    private static void runFromFiles(DistanceService service, Scanner scanner) {
        System.out.print("Путь к первому файлу (.csv, .json, .xml): ");
        Path file1 = Path.of(scanner.nextLine().trim());
        System.out.print("Путь ко второму файлу (.csv, .json, .xml): ");
        Path file2 = Path.of(scanner.nextLine().trim());
        System.out.print("Куда сохранить результат (расширение определит формат): ");
        Path out = Path.of(scanner.nextLine().trim());

        // Репозитории центров — по расширению
        CommunicationCenterRepository repo1 = RepositoryFactory.createCenterRepository(file1);
        CommunicationCenterRepository repo2 = RepositoryFactory.createCenterRepository(file2);
        List<CommunicationCenter> first  = repo1.findAll();
        List<CommunicationCenter> second = repo2.findAll();

        // Расчёт
        List<DistanceResult> results = service.calculateBetween(first, second);

        // Репозиторий результатов — тоже по расширению
        DistanceResultRepository outRepo = RepositoryFactory.createResultRepository(out);
        outRepo.replaceAll(results);

        System.out.println("Готово. Результатов: " + results.size()
                + " → " + out);
    }

    private static void appendDemo(Scanner scanner) {
        System.out.print("Путь к файлу (.csv, .json, .xml), в который добавить строку: ");
        Path file = Path.of(scanner.nextLine().trim());

        CommunicationCenterRepository repo = RepositoryFactory.createCenterRepository(file);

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

        boolean added = repo.append(cc);
        System.out.println(added ? "Строка добавлена." : "Такая строка уже есть в файле.");
    }

    private static void replaceDemo(Scanner scanner) {
        System.out.print("Путь к файлу (.csv, .json, .xml), который перезаписать: ");
        Path file = Path.of(scanner.nextLine().trim());

        CommunicationCenterRepository repo = RepositoryFactory.createCenterRepository(file);

        CommunicationCenter a = new CommunicationCenter(
                "УС-Демо-А", new GeoPoint(55.7558, 37.6173),
                "Московская", new GeoPoint(55.7558, 37.6173),
                null, null, "DEMO-A");
        CommunicationCenter b = new CommunicationCenter(
                "УС-Демо-Б", new GeoPoint(59.9343, 30.3351),
                "Ленинградская", new GeoPoint(59.9343, 30.3351),
                null, null, "DEMO-B");

        repo.replaceAll(List.of(a, b));
        System.out.println("Файл перезаписан двумя демо-центрами.");
    }
}