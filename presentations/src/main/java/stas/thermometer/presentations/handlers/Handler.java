package stas.thermometer.presentations.handlers;

public abstract class Handler {
    private Handler next;
    public Handler setNextHandler(Handler next) {
        this.next = next;
        return next;
    }
    public abstract boolean handle(String userInput);
    protected boolean handleNext(String userInput) {
        if (next == null) {
            return false;
        }
        return next.handle(userInput);
    }
}
