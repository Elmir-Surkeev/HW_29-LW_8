import java.time.LocalDateTime;

public class Record {
    //Есть возможность просто сделать String и просто получать getID();
    private final Car car;
    private LocalDateTime localDateTimeStart;
    private LocalDateTime localDateTimeEnd;
    private long deposit = 0;

    public Record(Car car, LocalDateTime i) {
        this.car = car;
        this.localDateTimeStart = i;
    }

    @Override
    public String toString() {
        return "Record{" +
                "car=" + car +
                ", localDateTimeStart=" + localDateTimeStart +
                ", localDateTimeEnd=" + localDateTimeEnd +
                '}';
    }

    public long getDeposit() {
        return deposit;
    }

    public void setDeposit(long deposit) {
        this.deposit = deposit;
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
