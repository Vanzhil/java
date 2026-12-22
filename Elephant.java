package study.park.species;
import study.park.Creature;
public final class Elephant extends Creature {
    public Elephant(String tag) { super(tag); }
    @Override public String habitat() { return "саванна"; }
    @Override public String act() { return "обливается водой из хобота"; }
}
