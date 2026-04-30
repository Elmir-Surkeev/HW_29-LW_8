import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Action {
    //После изменить на 200 количество максимально машин в городе
    private final int MAX_COUNT_CARS = 20;
    private final int MAX_WEIGHT_IN_PARKING = 20;
    private final int DAYS = 2;
    private final List<Car> cars = new ArrayList<>();
    private List<Record> journal = new ArrayList<>();
    private final Random rand = new Random();
    public void startApp() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime ldtEnd = now.plusDays(DAYS);

        //Создали 200 машин
        createCars(cars);
        int counter = 0;

        for (LocalDateTime i= now; i.isBefore(ldtEnd); i=i.plusMinutes(5)){
            //метод для переключения состояние машины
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
            }

            else if (car.getState() == State.IN_TRANSIT) {
                if (car.isParked()) {
                    for (Record record : journal) {
                        if (record.getCar().getId().equals(car.getId())
                                && record.getLocalDateTimeEnd() == null) {
                            record.setLocalDateTimeEnd(i);
                            counter--;
                            car.setParked(false);
                            break;
                        }
                    }
                }
            }
        }

        // Вывод журнала
       printJournal();
    }

    public void printJournal (){
        for (Record record : journal) {
            System.out.println("ID: " + record.getCar().getId());
            System.out.println("Статус: " + record.getCar().getState());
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

    //метод создания авто
    public void createCars(List<Car> cars) {
        for (int i=0; i< MAX_COUNT_CARS; i++){
            Car car = new Car(i);
            cars.add(car);
        }
    }

    //метод для смены состояния с вероятностью 3%
    public void changeState(Car car){
        if (Math.random() < 0.5){
            car.setState(car.getState().toggle());
           //System.out.println("Состояние машины изменилось");

        }else {
           // System.out.println("Состояние машины не изменилось");
        }
    }


    //Вывод времени
    public void printTime(LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println(time.format(formatter));
    }

}
