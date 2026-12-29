import com.mekanismbiggerteleporters.util.BiggerTeleporterUtil;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PortalOrientationTest {
    @Test
    void normalIsPerpendicularToBothFrameAxes() {
        for (Direction direction : Direction.values()) {
            for (boolean rotated : new boolean[]{false, true}) {
                Direction width = BiggerTeleporterUtil.widthDirection(direction, rotated);
                Direction normal = BiggerTeleporterUtil.portalNormal(direction, rotated);
                assertNotEquals(direction.getAxis(), width.getAxis());
                assertNotEquals(direction.getAxis(), normal.getAxis());
                assertNotEquals(width.getAxis(), normal.getAxis());
            }
        }
    }
}
