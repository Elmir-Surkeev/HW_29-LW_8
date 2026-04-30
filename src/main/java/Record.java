import java.time.LocalDateTime;

public class Record {
    //Есть возможность просто сделать String и просто получать getID();
    private final Car car;
    private final LocalDateTime localDateTimeStart = LocalDateTime.now();
    private LocalDateTime localDateTimeEnd;
    private long deposit = 0;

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
