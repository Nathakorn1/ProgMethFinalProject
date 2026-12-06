// logic/BombMole.java
package logic;

public class BombMole extends Mole {
    public BombMole() {
        super(-20, 1200);
    }

    @Override
    public String getImageName() {
        return "bomb_mole.png";
    }
}