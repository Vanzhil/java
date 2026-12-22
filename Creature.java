package study.park;
public abstract class Creature implements Actions {
    private final String tag;
    protected Creature(String tag) {
        if (tag == null || tag.isBlank()) throw new IllegalArgumentException("Нужно имя животного");
        this.tag = tag;
    }
    public final String tag() { return tag; }
    public abstract String habitat();
}
