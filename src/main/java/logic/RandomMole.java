// logic/RandomMole.java
package logic;

import java.util.Random;

public class RandomMole extends Mole {
    private Random random;

    public RandomMole() {
        super(0, 800);
        this.random = new Random();
    }

    @Override
    public int onWhack() {
        if (!isVisible()) {
            return 0;
        }
        hide();
        return random.nextInt(101) - 50;
    }

    @Override
    public String getImageName() {
        return "random_mole.png";
    }
}