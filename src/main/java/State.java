public enum State {
    ON_PARKING,
    IN_TRANSIT;

    public State toggle(){
        if(this == ON_PARKING){
            return IN_TRANSIT;
        }else {
            return ON_PARKING;
        }
    }
}
