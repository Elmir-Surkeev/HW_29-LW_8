import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Action {
    private final int MAX_COUNT_CARS = 50;
    private final int MAX_WEIGHT_IN_PARKING = 20;
    private final int DAYS = 30;
    private final int COIN = 2;
    private final int FREE_MINUTES = 30;
    private final List<Car> cars = new ArrayList<>();
    private List<Record> journal = new ArrayList<>();
    private final Random rand = new Random();
    private Scanner sc = new Scanner(System.in);
    public void startApp() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime ldtEnd = now.plusDays(DAYS);

        createCars(cars);
        int counter = 0;

        for (LocalDateTime i = now; i.isBefore(ldtEnd); i = i.plusMinutes(5)) {
            Car car = cars.get(rand.nextInt(MAX_COUNT_CARS));
            changeState(car);

            if (car.getState() == State.ON_PARKING) {

                if (counter < MAX_WEIGHT_IN_PARKING && !car.isParked()) {
                    Record record = new Record(car, i);
                    journal.add(record);
                    car.setParked(true);
                    counter++;
                } else if (counter >= MAX_WEIGHT_IN_PARKING) {
                    System.out.println("Парковка заполнена!");
                }
            } else if (car.getState() == State.IN_TRANSIT) {
                if (car.isParked()) {
                    for (Record record : journal) {
                        if (record.getCar().getId().equals(car.getId())
                                && record.getLocalDateTimeEnd() == null) {
                            record.setLocalDateTimeEnd(i);
                            record.setDeposit(calculateDeposit(record));

                            // место освобождается при любом выезде, даже бесплатном
                            counter--;
                            car.setParked(false);
                            break;
                        }
                    }
                }
            }
        }
        printJournal();

        System.out.println("Симуляция 30 дней прошла успешно");
        System.out.println(
                "Введите 1 для вывода мин, макс, сред заработок за период симуляций" +
                        "\n 2 для заработка за определенный день" +
                        "\n 3 для десяти машин стоявших на парковке больше всего" +
                        "\n 4 для количества машин стоящих менее 30 мин" +
                        "\n 5 по номеру машины вывод дней когда она была на парковке" +
                        "\n 6 процент загруженности парковки в день" +
                        "\n 7 список машин за определенный час/день" +
                        "\n 8 гистограмма среднего кол занятых мест каждый день" +
                        "\n 9 ежедневный средний заработок за весь период" +
                        "\n 10 общее кол машин припаркованных менее 30 мин в день"
        );

        try {
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    getMinMaxAvgDeposit();
                    break;
                case 2:
                    getDepositByDay();
                    break;
                case 3:
                    getTopTenCarsByTime();
                    break;
                case 4:
                    getCountCarsLessThanHalfHour();
                    break;
                case 5:
                    getCarHistoryById();
                    break;
                case 6:
                    getParkingLoadPercent();
                    break;
                case 7:
                    getCarsByHourAndDay();
                    break;
                case 8:
                    drawHistogramAvgOccupied();
                    break;
                case 9:
                    drawHistogramDailyEarnings();
                    break;
                case 10:
                    drawHistogramCarsLessThanHalfHour();
                    break;
                default:
                    System.out.println("Введите корректное значение от 1 до 10");
            }
        } catch (InputMismatchException e) {
            System.out.println("Ошибка — введите число!");
            sc.nextLine();
        }
    }

    public void getMinMaxAvgDeposit() {
        long min = Long.MAX_VALUE;
        long max = Long.MIN_VALUE;
        long sum = 0;
        int count = 0;

        for (Record record : journal) {
            if (record.getLocalDateTimeEnd() == null) continue;

            long deposit = record.getDeposit();

            if (deposit < min) min = deposit;
            if (deposit > max) max = deposit;
            sum += deposit;
            count++;
        }

        if (count == 0) {
            System.out.println("Нет данных");
            return;
        }

        System.out.println(
                "Минимальный заработок: " + min +
                        "\nМаксимальный заработок: " + max +
                        "\nСредний заработок: " + (sum / count) +
                        "\nОбщий заработок: " + sum
        );
    }

    public void getDepositByDay() {
        System.out.println("Введите дату (dd.MM.yyyy):");
        String input = sc.next();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate searchDate = LocalDate.parse(input, formatter);

        long totalDeposit = 0;

        for (Record record : journal) {
            if (record.getLocalDateTimeEnd() == null) continue;

            LocalDate recordDate = record.getLocalDateTimeStart().toLocalDate();

            if (recordDate.equals(searchDate)) {
                totalDeposit += record.getDeposit();
            }
        }

        System.out.println("Дата: " + input);
        System.out.println("Общий заработок за день " + totalDeposit + " центов");
    }


    public void getTopTenCarsByTime() {
        List<Record> recordsTopTenCarByTime = new ArrayList<>(journal);

        recordsTopTenCarByTime.sort((a, b) -> {
            long minA = calculateMinutes(a);
            long minB = calculateMinutes(b);
            return Long.compare(minB, minA);
        });

        int limit = Math.min(recordsTopTenCarByTime.size(), 10);

        for (int i = 0; i < limit; i++) {
            Record record = recordsTopTenCarByTime.get(i);
            System.out.println((i + 1) + " Id " + record.getCar().getId()
                    + " Время: " + calculateMinutes(record) + " минут");
        }

    }

    public void getCountCarsLessThanHalfHour() {
        int countCarLessHalfHour = 0;

        for (Record record : journal) {

            if (record.getLocalDateTimeEnd() == null) continue;

            long minutes = calculateMinutes(record);

            if (minutes < 30) {
                countCarLessHalfHour++;
            }

        }

        System.out.println("Количество машин стоявших менее 30 минут: " + countCarLessHalfHour);
    }

    public void getCarHistoryById() {
        System.out.println("Введите Id машины: ");
        String searchId = sc.next();

        boolean found = false;

        for (Record record : journal) {

            if (record.getCar().getId().equals(searchId)) {
                found = true;
                System.out.println("Дата заезда: ");
                printTime(record.getLocalDateTimeStart());

                if (record.getLocalDateTimeEnd() != null) {
                    System.out.println("Дата выезда: ");
                    printTime(record.getLocalDateTimeEnd());
                    System.out.println("Оплачено: " + record.getDeposit());
                } else {
                    System.out.println("Ещё на парковке");
                }

                System.out.println("----------");
            }

        }

        if (!found) {
            System.out.println("Машина с Id " + searchId + " не найдена");
        }
    }

    // стоянка меньше 30 минут бесплатна, иначе платим за каждую минуту с 9 до 21
    public long calculateDeposit(Record record) {
        if (calculateMinutes(record) < FREE_MINUTES) {
            return 0;
        }
        return calculatePaidTime(record) * COIN;
    }

    public long calculatePaidTime(Record record) {
        LocalDateTime start = record.getLocalDateTimeStart();
        LocalDateTime end = record.getLocalDateTimeEnd();
        long paidTime = 0;

        for (LocalDateTime t = start; t.isBefore(end); t = t.plusMinutes(1)) {
            int hour = t.getHour();
            if (hour >= 9 && hour < 21) {
                paidTime++;
            }
        }
        return paidTime;
    }


    public long calculateMinutes(Record record) {
        if (record.getLocalDateTimeEnd() == null) return 0;

        long minutes = ChronoUnit.MINUTES.between(
                record.getLocalDateTimeStart(),
                record.getLocalDateTimeEnd()
        );

        return minutes;
    }


    public void printJournal (){
        for (Record record : journal) {
            System.out.println("Id: " + record.getCar().getId());
            System.out.println("Статус: " + record.getCar().getState());
            System.out.println("Оплачено: " + record.getDeposit());
            printTime(record.getLocalDateTimeStart());

            if (record.getLocalDateTimeEnd() != null) {
                System.out.println("Вышел с парковки");
                printTime(record.getLocalDateTimeEnd());
            } else {
                System.out.println("Ещё на парковке");
            }
            System.out.println("----------");
        }
    }

    public void createCars(List<Car> cars) {
        for (int i=0; i< MAX_COUNT_CARS; i++){
            Car car = new Car(i);
            cars.add(car);
        }
    }

    public void changeState(Car car){
        if (Math.random() < 0.03){
            car.setState(car.getState().toggle());
        }
    }

    public void printTime(LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println(time.format(formatter));
    }


    public void getParkingLoadPercent() {
        System.out.println("Введите дату (dd.MM.yyyy):");
        String input = sc.next();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate searchDate = LocalDate.parse(input, formatter);

        int totalOccupied = 0;
        int iterations = 0;

        LocalDateTime dayStart = searchDate.atTime(0, 0);
        LocalDateTime dayEnd = searchDate.atTime(23, 59);

        for (LocalDateTime t = dayStart; t.isBefore(dayEnd); t = t.plusMinutes(5)) {
            int occupiedNow = 0;

            for (Record record : journal) {
                boolean started = !record.getLocalDateTimeStart().isAfter(t);
                boolean notEnded = record.getLocalDateTimeEnd() == null
                        || record.getLocalDateTimeEnd().isAfter(t);

                if (started && notEnded) {
                    occupiedNow++;
                }
            }

            totalOccupied += occupiedNow;
            iterations++;
        }

        if (iterations == 0) {
            System.out.println("Нет данных");
            return;
        }

        double avgOccupied = (double) totalOccupied / iterations;
        double percent = (avgOccupied / MAX_WEIGHT_IN_PARKING) * 100;

        System.out.printf("Среднее занятых мест: %.1f%n", avgOccupied);
        System.out.printf("Средняя загруженность: %.1f%%%n", percent);
        System.out.printf("Свободных мест: %.1f%n", MAX_WEIGHT_IN_PARKING - avgOccupied);
    }
    public void drawHistogramAvgOccupied() {
        Canvas canvas = new Canvas(80, 20);
        canvas.drawBorder("*");
        canvas.printTextLine(2, 1, "Среднее занятых мест по дням");

        LocalDate start = journal.get(0).getLocalDateTimeStart().toLocalDate();

        double[] avgPerDay = new double[DAYS];
        double maxVal = 0;

        for (int d = 0; d < DAYS; d++) {
            LocalDate day = start.plusDays(d);
            LocalDateTime dayStart = day.atTime(0, 0);
            LocalDateTime dayEnd = day.atTime(23, 59);

            int totalOccupied = 0;
            int iterations = 0;

            for (LocalDateTime t = dayStart; t.isBefore(dayEnd); t = t.plusMinutes(5)) {
                int occupiedNow = 0;

                for (Record record : journal) {
                    boolean started = !record.getLocalDateTimeStart().isAfter(t);
                    boolean notEnded = record.getLocalDateTimeEnd() == null
                            || record.getLocalDateTimeEnd().isAfter(t);

                    if (started && notEnded) {
                        occupiedNow++;
                    }
                }
                totalOccupied += occupiedNow;
                iterations++;
            }

            avgPerDay[d] = iterations > 0 ? (double) totalOccupied / iterations : 0;
            if (avgPerDay[d] > maxVal) maxVal = avgPerDay[d];
        }

        int chartHeight = canvas.getHeight() - 3;
        int barWidth = (canvas.getWidth() - 2) / DAYS;

        for (int d = 0; d < DAYS; d++) {
            int barHeight = maxVal > 0
                    ? (int) (avgPerDay[d] / maxVal * chartHeight)
                    : 0;
            int x = 1 + d * barWidth;

            for (int h = 0; h < barHeight; h++) {
                int y = canvas.getHeight() - 2 - h;
                canvas.setPixel(x, y, "$");
            }

            canvas.printTextLine(x, canvas.getHeight() - 1, String.valueOf(d + 1));
        }

        System.out.println(canvas);
    }
    public void drawHistogramDailyEarnings() {
        Canvas canvas = new Canvas(80, 20);
        canvas.drawBorder("*");
        canvas.printTextLine(2, 1, "Средний заработок по дням");

        LocalDate start = journal.get(0).getLocalDateTimeStart().toLocalDate();

        long[] earningsPerDay = new long[DAYS];
        long maxVal = 0;

        for (int d = 0; d < DAYS; d++) {
            LocalDate day = start.plusDays(d);
            long total = 0;
            int count = 0;

            for (Record record : journal) {
                if (record.getLocalDateTimeEnd() == null) continue;
                if (!record.getLocalDateTimeStart().toLocalDate().equals(day)) continue;

                total += record.getDeposit();
                count++;
            }

            earningsPerDay[d] = count > 0 ? total / count : 0;
            if (earningsPerDay[d] > maxVal) maxVal = earningsPerDay[d];
        }

        int chartHeight = canvas.getHeight() - 3;
        int barWidth = (canvas.getWidth() - 2) / DAYS;

        for (int d = 0; d < DAYS; d++) {
            int barHeight = maxVal > 0
                    ? (int) ((double) earningsPerDay[d] / maxVal * chartHeight)
                    : 0;
            int x = 1 + d * barWidth;

            for (int h = 0; h < barHeight; h++) {
                int y = canvas.getHeight() - 2 - h;
                canvas.setPixel(x, y, "$");
            }

            canvas.printTextLine(x, canvas.getHeight() - 1, String.valueOf(d + 1));
        }

        System.out.println(canvas);
    }
    public void getCarsByHourAndDay() {
        System.out.println("Введите дату (dd.MM.yyyy):");
        String inputDate = sc.next();
        System.out.println("Введите час (0-23):");
        int hour = sc.nextInt();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate searchDate = LocalDate.parse(inputDate, formatter);

        boolean found = false;

        for (Record record : journal) {
            LocalDate recordDate = record.getLocalDateTimeStart().toLocalDate();
            int recordHour = record.getLocalDateTimeStart().getHour();

            if (recordDate.equals(searchDate) && recordHour == hour) {
                found = true;
                System.out.println("ID: " + record.getCar().getId());
                printTime(record.getLocalDateTimeStart());

                if (record.getLocalDateTimeEnd() != null) {
                    System.out.println("Выехал: ");
                    printTime(record.getLocalDateTimeEnd());
                } else {
                    System.out.println("Ещё на парковке");
                }
                System.out.println("----------");
            }
        }

        if (!found) {
            System.out.println("За этот час машин не найдено");
        }
    }
    public void drawHistogramCarsLessThanHalfHour() {
        Canvas canvas = new Canvas(80, 20);
        canvas.drawBorder("*");
        canvas.printTextLine(2, 1, "Машин менее 30 мин по дням");

        LocalDate start = journal.get(0).getLocalDateTimeStart().toLocalDate();

        int[] countPerDay = new int[DAYS];
        int maxVal = 0;

        for (int d = 0; d < DAYS; d++) {
            LocalDate day = start.plusDays(d);

            for (Record record : journal) {
                if (record.getLocalDateTimeEnd() == null) continue;
                if (!record.getLocalDateTimeStart().toLocalDate().equals(day)) continue;

                if (calculateMinutes(record) < 30) {
                    countPerDay[d]++;
                }
            }

            if (countPerDay[d] > maxVal) maxVal = countPerDay[d];
        }

        int chartHeight = canvas.getHeight() - 3;
        int barWidth = (canvas.getWidth() - 2) / DAYS;

        for (int d = 0; d < DAYS; d++) {
            int barHeight = maxVal > 0
                    ? (int) ((double) countPerDay[d] / maxVal * chartHeight)
                    : 0;
            int x = 1 + d * barWidth;

            for (int h = 0; h < barHeight; h++) {
                int y = canvas.getHeight() - 2 - h;
                canvas.setPixel(x, y, "$");
            }

            canvas.printTextLine(x, canvas.getHeight() - 1, String.valueOf(d + 1));
        }

        System.out.println(canvas);
    }
}
