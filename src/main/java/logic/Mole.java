package logic;

public abstract class Mole implements Whackable {
    private boolean visible;
    protected int baseScore;
    private int showDurationMs;

    public Mole(int baseScore, int showDurationMs) {
        this.baseScore = baseScore;
        this.showDurationMs = showDurationMs;
        this.visible = false;
    }

    public void popUp() {
        this.visible = true;
    }

    public void hide() {
        this.visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public int getShowDurationMs() {
        return showDurationMs;
    }

    @Override
    public int onWhack() {
        if (!isVisible()) {
            return 0;
        }
        hide();
        return baseScore;
    }

    public abstract String getImageName();
}