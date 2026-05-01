import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Action {
    private final int MAX_COUNT_CARS = 200;
    private final int MAX_WEIGHT_IN_PARKING = 20;
    private final int DAYS = 30;
    private final int COIN = 2;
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
                    Record record = new Record(car);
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

                            long counterMinutes = calculateMinutes(record);

                            if (counterMinutes < 30) {
                                record.setDeposit(0);
                            }

                            long paidMinutes = calculatePaidTime(record);
                            long deposit = paidMinutes * COIN;
                            record.setDeposit(deposit);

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
                    // getParkingLoadPercent()
                    break;
                case 7:
                    // getCarsByHourAndDay()
                    break;
                case 8:
                    // drawHistogramAvgOccupied()
                    break;
                case 9:
                    // drawHistogramDailyEarnings()
                    break;
                case 10:
                    // drawHistogramCarsLessThan30Min()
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

        System.out.println("Минимальный заработок: " + min);
        System.out.println("Максимальный заработок: " + max);
        System.out.println("Средний заработок: " + (sum / count));
        System.out.println("Общий заработок: " + sum);
    }

    public void getDepositByDay() {
        System.out.println("\"Введите дату (dd.MM.yyyy):");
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
            System.out.println("Машина с ID " + searchId + " не найдена");
        }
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
        if (record.getLocalDateTimeEnd() == null) {
            System.out.println("Машина ещё на парковке");
            return 0;
        }

        long minutes = ChronoUnit.MINUTES.between(
                record.getLocalDateTimeStart(),
                record.getLocalDateTimeEnd()
        );

        return minutes;
    }


    public void printJournal (){
        for (Record record : journal) {
            System.out.println("ID: " + record.getCar().getId());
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
        if (Math.random() < 0.5){
            car.setState(car.getState().toggle());

        }
    }

    public void printTime(LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println(time.format(formatter));
    }

}
