import java.time.*;
import java.util.*;
import java.util.stream.*;
import java.awt.*;

public class StatisticsService {

    private List<Record> journal;

    public StatisticsService(List<Record> journal) {
        this.journal = journal;
    }

    // 1. Машины < 30 мин
    public void getCountCarsLessThanHalfHour() {
        long count = journal.stream()
                .filter(r -> r.getLocalDateTimeEnd() != null)
                .filter(r -> Duration.between(
                        r.getLocalDateTimeStart(),
                        r.getLocalDateTimeEnd()
                ).toMinutes() < 30)
                .count();

        System.out.println("Машин < 30 мин: " + count);
    }

    // 2. История по ID
    public void getCarHistoryById() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Введите ID машины: ");
        String id = sc.nextLine();

        journal.stream()
                .filter(r -> r.getCar().toString().equals(id))
                .forEach(System.out::println);
    }

    // 3. Загруженность
    public void getParkingLoadPercent() {
        Map<LocalDate, Long> map = journal.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getLocalDateTimeStart().toLocalDate(),
                        Collectors.counting()
                ));

        map.forEach((date, count) -> {
            double percent = count / 20.0 * 100;
            System.out.println(date + ": " + percent + "%");
        });
    }

    // 4. Машины за час / день
    public void getCarsByHourAndDay() {
        Scanner sc = new Scanner(System.in);

        System.out.println("1 - день, 2 - час");
        int t = sc.nextInt();

        if (t == 1) {
            System.out.print("Дата yyyy-mm-dd: ");
            String d = sc.next();

            journal.stream()
                    .filter(r -> r.getLocalDateTimeStart().toLocalDate().toString().equals(d))
                    .forEach(r -> System.out.println(r.getCar()));
        } else {
            System.out.print("Час: ");
            int h = sc.nextInt();

            journal.stream()
                    .filter(r -> r.getLocalDateTimeStart().getHour() == h)
                    .forEach(r -> System.out.println(r.getCar()));
        }
    }

    // Гистограмма (общая)
    private void drawHistogram(List<Double> data) {
        Frame f = new Frame();
        f.setSize(600, 400);

        f.add(new Canvas() {
            public void paint(Graphics g) {
                int x = 50;
                for (Double v : data) {
                    int h = (int) (v * 5);
                    g.fillRect(x, 300 - h, 20, h);
                    x += 30;
                }
            }
        });

        f.setVisible(true);
    }

    // 5. Гистограмма занятости
    public void drawHistogramAvgOccupied() {
        List<Double> data = journal.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getLocalDateTimeStart().toLocalDate(),
                        Collectors.counting()
                ))
                .values()
                .stream()
                .map(Long::doubleValue)
                .toList();

        drawHistogram(data);
    }

    // 6. Гистограмма дохода
    public void drawHistogramDailyEarnings() {
        List<Double> data = journal.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getLocalDateTimeStart().toLocalDate(),
                        Collectors.summingDouble(Record::getDeposit)
                ))
                .values()
                .stream()
                .toList();

        drawHistogram(data);
    }

    // 7. Гистограмма <30 мин
    public void drawHistogramCarsLessThan30Min() {
        List<Double> data = journal.stream()
                .filter(r -> r.getLocalDateTimeEnd() != null)
                .filter(r -> Duration.between(
                        r.getLocalDateTimeStart(),
                        r.getLocalDateTimeEnd()
                ).toMinutes() < 30)
                .collect(Collectors.groupingBy(r -> r.getLocalDateTimeStart().toLocalDate(),
                        Collectors.counting()
                ))
                .values()
                .stream()
                .map(Long::doubleValue)
                .toList();

        drawHistogram(data);
    }
}
