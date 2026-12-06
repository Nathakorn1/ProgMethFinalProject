package logic;

import java.util.Random;

public class GameEngine {
    private Mole[] holes;
    private int score;
    private int timeLeft;
    private boolean running;
    private Random random;

    public GameEngine() {
        this.holes = new Mole[9];
        this.random = new Random();
        resetGame();
    }

    public void resetGame() {
        this.score = 0;
        this.timeLeft = 60;
        this.running = false;
        for (int i = 0; i < holes.length; i++) {
            holes[i] = new NormalMole();
            holes[i].hide();
        }
    }

    public Mole spawnRandomMole(int holeIndex) {
        if (holeIndex < 0 || holeIndex >= holes.length) {
            return null;
        }
        int chance = random.nextInt(100);
        Mole newMole;
        if (chance < 45) {
            newMole = new NormalMole();      // 45% ตุ่นธรรมดา (+10)
        } else if (chance < 70) {
            newMole = new HelmetMole();      // 25% ตุ่นใส่หมวก (ตี 2 ที ได้ +30)
        } else if (chance < 85) {
            newMole = new RandomMole();      // 15% ตุ่นสุ่มคะแนน (-50 ถึง +50)
        } else {
            newMole = new BombMole();        // 15% ตุ่นระเบิด (-20)
        }
        newMole.popUp();
        holes[holeIndex] = newMole;
        return newMole;
    }

    public int whackHole(int holeIndex) {
        if (!running || holeIndex < 0 || holeIndex >= holes.length) {
            return 0;
        }
        int delta = holes[holeIndex].onWhack();
        score = Math.max(0, score + delta);
        return delta;
    }

    public void tickSecond() {
        if (running && timeLeft > 0) {
            timeLeft--;
            if (timeLeft == 0) {
                running = false;
            }
        }
    }

    public void setMoleAt(int index, Mole mole) {
        if (index >= 0 && index < holes.length && mole != null) {
            holes[index] = mole;
        }
    }

    public Mole getMoleAt(int index) {
        if (index < 0 || index >= holes.length) {
            return null;
        }
        return holes[index];
    }

    public int getScore() {
        return score;
    }

    public int getTimeLeft() {
        return timeLeft;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}