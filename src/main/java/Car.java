public class Car {
    private String id;
    private State state;
    private boolean isParked = false;

    public Car(int i) {
        this.id = String.valueOf(i);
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

    public boolean isParked() { return isParked; }
    public void setParked(boolean parked) { isParked = parked; }

    @Override
    public String toString() {
        return "Car{" +
                "id='" + id + '\'' +
                ", state=" + state +
                '}';
    }


}
