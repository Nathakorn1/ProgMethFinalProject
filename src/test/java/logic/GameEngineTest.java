package logic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
    }

    @Test
    void testInitialStateAndReset() {
        assertEquals(0, engine.getScore());
        assertEquals(60, engine.getTimeLeft());
        assertFalse(engine.isRunning());

        for (int i = 0; i < 9; i++) {
            Mole mole = engine.getMoleAt(i);
            assertNotNull(mole);
            assertFalse(mole.isVisible());
        }

        // ทดสอบเปลี่ยนค่าแล้วสั่ง resetGame()
        engine.setRunning(true);
        NormalMole mole = new NormalMole();
        mole.popUp();
        engine.setMoleAt(0, mole);
        engine.whackHole(0);
        engine.tickSecond();

        engine.resetGame();
        assertEquals(0, engine.getScore());
        assertEquals(60, engine.getTimeLeft());
        assertFalse(engine.isRunning());
        assertFalse(engine.getMoleAt(0).isVisible());
    }

    @Test
    void testNormalMoleWhackAndPreventDoubleClick() {
        engine.setRunning(true);
        NormalMole normalMole = new NormalMole();
        normalMole.popUp();
        engine.setMoleAt(0, normalMole);

        assertEquals("normal_mole.png", normalMole.getImageName());

        // ตีครั้งแรกได้ +10 และซ่อนทันที
        int firstHit = engine.whackHole(0);
        assertEquals(10, firstHit);
        assertEquals(10, engine.getScore());
        assertFalse(normalMole.isVisible());

        // กดซ้ำหลุมเดิมตอนตุ่นซ่อนแล้วต้องได้ 0 คะแนน (ป้องกันบั๊กกดเบิ้ล)
        int secondHit = engine.whackHole(0);
        assertEquals(0, secondHit);
        assertEquals(10, engine.getScore());
    }

    @Test
    void testBombMoleAndScoreFloorAtZero() {
        engine.setRunning(true);

        // เก็บคะแนนให้ได้ 10 คะแนนก่อน
        NormalMole normalMole = new NormalMole();
        normalMole.popUp();
        engine.setMoleAt(0, normalMole);
        engine.whackHole(0);
        assertEquals(10, engine.getScore());

        // โดนระเบิด (-20) คะแนนต้องหยุดที่ 0 ไม่ติดลบ (-10)
        BombMole bombMole = new BombMole();
        bombMole.popUp();
        engine.setMoleAt(1, bombMole);

        assertEquals("bomb_mole.png", bombMole.getImageName());
        int delta = engine.whackHole(1);
        assertEquals(-20, delta);
        assertEquals(0, engine.getScore());
        assertFalse(bombMole.isVisible());
    }

    @Test
    void testHelmetMoleTwoHitsAndImageChange() {
        engine.setRunning(true);
        HelmetMole helmetMole = new HelmetMole();
        helmetMole.popUp();
        engine.setMoleAt(2, helmetMole);

        assertTrue(helmetMole.hasHelmet());
        assertEquals("helmet_mole.png", helmetMole.getImageName());

        // ตีครั้งที่ 1: หมวกแตก ได้ 0 คะแนน ตุ่นยังไม่ซ่อน และรูปเปลี่ยนเป็นหมวกแตก
        int firstHit = engine.whackHole(2);
        assertEquals(0, firstHit);
        assertFalse(helmetMole.hasHelmet());
        assertTrue(helmetMole.isVisible());
        assertEquals("helmet_cracked.png", helmetMole.getImageName());
        assertEquals(0, engine.getScore());

        // ตีครั้งที่ 2: ตุ่นมุดหนี และได้ +30 คะแนน
        int secondHit = engine.whackHole(2);
        assertEquals(30, secondHit);
        assertFalse(helmetMole.isVisible());
        assertEquals(30, engine.getScore());

        // โผล่รอบใหม่หมวกต้องกลับมาสมบูรณ์
        helmetMole.popUp();
        assertTrue(helmetMole.hasHelmet());
        assertEquals("helmet_mole.png", helmetMole.getImageName());
    }

    @Test
    void testRandomMoleScoreRange() {
        engine.setRunning(true);
        RandomMole randomMole = new RandomMole();
        assertEquals("random_mole.png", randomMole.getImageName());

        // ทดสอบสุ่ม 100 ครั้ง คะแนนที่ได้ต้องอยู่ในช่วง -50 ถึง 50 เสมอ
        for (int i = 0; i < 100; i++) {
            randomMole.popUp();
            engine.setMoleAt(3, randomMole);
            int delta = engine.whackHole(3);
            assertTrue(delta >= -50 && delta <= 50, "Score out of range: " + delta);
            assertFalse(randomMole.isVisible());
        }
    }

    @Test
    void testWhackWhenNotRunningAndOutOfBounds() {
        NormalMole mole = new NormalMole();
        mole.popUp();
        engine.setMoleAt(0, mole);

        // เกมยังไม่เริ่ม กดตีต้องได้ 0 และตุ่นไม่หาย
        assertEquals(0, engine.whackHole(0));
        assertTrue(mole.isVisible());

        // ทดสอบ Index นอกขอบเขตอาเรย์ (0-8) ต้องไม่เกิด Exception
        engine.setRunning(true);
        assertEquals(0, engine.whackHole(-1));
        assertEquals(0, engine.whackHole(9));
        assertNull(engine.spawnRandomMole(-1));
        assertNull(engine.spawnRandomMole(9));
        assertNull(engine.getMoleAt(-1));
        assertNull(engine.getMoleAt(9));
    }

    @Test
    void testTimerCountdownAndAutoStop() {
        // ยังไม่เริ่มเกม เวลาก็ต้องไม่ลด
        engine.tickSecond();
        assertEquals(60, engine.getTimeLeft());

        engine.setRunning(true);
        for (int i = 0; i < 59; i++) {
            engine.tickSecond();
            assertTrue(engine.isRunning());
        }
        assertEquals(1, engine.getTimeLeft());

        // วินาทีที่ 60 เวลาเหลือ 0 และเกมต้องหยุดอัตโนมัติ
        engine.tickSecond();
        assertEquals(0, engine.getTimeLeft());
        assertFalse(engine.isRunning());
    }
}