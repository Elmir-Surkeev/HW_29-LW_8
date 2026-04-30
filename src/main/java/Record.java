import java.time.LocalDateTime;

public class Record {
    //Есть возможность просто сделать String и просто получать getID();
    private final Car car;
    private final LocalDateTime localDateTimeStart = LocalDateTime.now();
    private LocalDateTime localDateTimeEnd;

    @Override
    public String toString() {
        return "Record{" +
                "car=" + car +
                ", localDateTimeStart=" + localDateTimeStart +
                ", localDateTimeEnd=" + localDateTimeEnd +
                '}';
    }

    public Record(Car car) {
        this.car = car;
    }

    public Car getCar() {
        return car;
    }

    public LocalDateTime getLocalDateTimeStart() {
        return localDateTimeStart;
    }

    public LocalDateTime getLocalDateTimeEnd() {
        return localDateTimeEnd;
    }

    public void setLocalDateTimeEnd(LocalDateTime localDateTimeEnd) {
        this.localDateTimeEnd = localDateTimeEnd;
    }
}
