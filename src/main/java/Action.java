import java.util.ArrayList;
import java.util.List;

public class Action {
    //После изменить на 200 количество максимально машин в городе
    private final int MAX_COUNT_CARS = 20;
    private final int MAX_WEIGHT_IN_PARKING = 20;
    private List<Car> cars = new ArrayList<>();

    public void startApp() {

        for (int i=0; i< MAX_COUNT_CARS; i++){
            Car car = new Car();
            cars.add(car);
            System.out.println(car.toString());
        }

        System.out.println(cars.size());

    }
}
