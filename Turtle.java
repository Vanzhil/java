package study.park.species;
import study.park.Creature;
public final class Turtle extends Creature {
    public Turtle(String tag) { super(tag); }
    @Override public String habitat() { return "пресный водоём"; }
    @Override public String act() { return "греется на камне"; }
}
