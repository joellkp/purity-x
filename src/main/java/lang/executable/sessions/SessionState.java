package lang.executable.sessions;

public enum SessionState {

    DEFAULT(0),
    STATE_1(1),
    STATE_2(2),
    STATE_3(3),
    STATE_4(4),
    STATE_5(5),
    ;

    private final int state;

    SessionState(final int state) {
        this.state = state;
    }

    public int toInt() {
        return state;
    }
}
