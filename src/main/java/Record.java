import java.time.LocalDateTime;

public class Record {
    //Есть возможность просто сделать String и просто получать getID();
    private final Car car;
    private LocalDateTime localDateTimeNow;
    private LocalDateTime localDateTimeEnd;

    public Record(Car car, LocalDateTime localDateTimeNow, LocalDateTime localDateTimeEnd) {
        this.car = car;
        this.localDateTimeNow = localDateTimeNow;
        this.localDateTimeEnd = localDateTimeEnd;
    }

    public Record(Car car) {
        this.car = car;
    }
}
