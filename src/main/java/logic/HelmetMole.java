// logic/HelmetMole.java
package logic;

public class HelmetMole extends Mole {
    private boolean hasHelmet;

    public HelmetMole() {
        super(30, 1600);
        this.hasHelmet = true;
    }

    @Override
    public void popUp() {
        super.popUp();
        this.hasHelmet = true;
    }

    @Override
    public int onWhack() {
        if (!isVisible()) {
            return 0;
        }
        if (hasHelmet) {
            hasHelmet = false;
            return 0;
        }
        hide();
        return baseScore;
    }

    public boolean hasHelmet() {
        return hasHelmet;
    }

    @Override
    public String getImageName() {
        return hasHelmet ? "helmet_mole.png" : "helmet_cracked.png";
    }
}