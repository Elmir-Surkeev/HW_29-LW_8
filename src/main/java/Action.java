import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Action {
    //После изменить на 200 количество максимально машин в городе
    private final int MAX_COUNT_CARS = 20;
    private final int MAX_WEIGHT_IN_PARKING = 20;
    private final List<Car> cars = new ArrayList<>();
    private List<Record> journal = new ArrayList<>();
    private final Random rand = new Random();

    public void startApp() {

        //Создали 200 машин
        for (int i=0; i< MAX_COUNT_CARS; i++){
            Car car = new Car();
            cars.add(car);
        }


        //метод для переключения состояние машины вне зависимости от состояния машины
        changeState(cars.get(rand.nextInt(MAX_COUNT_CARS)));

    }



    //метод для смены состояния с вероятностью 3%
    public void changeState(Car car){
        if (Math.random() < 0.5){
            car.setState(car.getState().toggle());
        }
    }

}
