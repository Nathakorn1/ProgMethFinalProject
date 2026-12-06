// logic/NormalMole.java
package logic;

public class NormalMole extends Mole {
    public NormalMole() {
        super(10, 1200);
    }

    @Override
    public String getImageName() {
        return "normal_mole.png";
    }
}