import java.util.UUID;

public class Car {
    private String id;
    private State state;

    public Car() {
        this.id = UUID.randomUUID().toString();
        this.state = State.IN_TRANSIT;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Car{" +
                "id='" + id + '\'' +
                ", state=" + state +
                '}';
    }


}
