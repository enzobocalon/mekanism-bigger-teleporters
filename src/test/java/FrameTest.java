import com.mekanismbiggerteleporters.util.Frame;
import org.junit.jupiter.api.Test;

public class FrameTest {
    @Test
    void checkFrames() {
        for (int w = 3; w <= 23; w += 2) {
            for (int h = 4; h <= 23; h++) {
                verify(new Frame(w, h, false));
                verify(new Frame(w, h, true));
            }
        }
        reject(new Frame(25, 4, false));
        reject(new Frame(3, 24, true));
        reject(new Frame(5, 3, false));
    }

    static boolean border(Frame f, int d, int x, boolean rotated) {
        return f.rotated() == rotated && d < f.height() && Math.abs(x) <= f.width() / 2 &&
                (d == 0 || d == f.height() - 1 || Math.abs(x) == f.width() / 2);
    }

    static void verify(Frame f) {
        Frame found = Frame.findFrame((d, x, r) -> border(f, d, x, r));
        if (!f.equals(found)) throw new AssertionError(f + " found " + found);
        if (Frame.findFrame((d, x, r) -> d != 1 && border(f, d, x, r)) != null ||
                Frame.findFrame((d, x, r) -> x != 0 && border(f, d, x, r)) != null) {
            throw new AssertionError("Incomplete frame accepted " + f);
        }
    }

    static void reject(Frame f) {
        if (Frame.findFrame((d, x, r) -> border(f, d, x, r)) != null) throw new AssertionError(f);
    }
}
