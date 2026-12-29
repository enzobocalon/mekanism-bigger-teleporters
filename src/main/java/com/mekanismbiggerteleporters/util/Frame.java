package com.mekanismbiggerteleporters.util;

public record Frame(int width, int height, boolean rotated) {
    private static final boolean[] ROTATIONS = {false, true};
    public static final Frame DEFAULT = new Frame(3, 4, false);

    @FunctionalInterface
    public interface FrameBlockChecker {
        boolean isFrameBlock(int depth, int offset, boolean rotated);
    }

    public static Frame findFrame(FrameBlockChecker checker) {
        for (int halfWidth = 1; halfWidth <= 11; halfWidth++) {
            for (boolean rotated : ROTATIONS) {
                if (!isFrameRowComplete(checker, 0, halfWidth, rotated)) continue;
                for (int depth = 1; depth <= 22; depth++) {
                    // A gap in either side rules out all taller frames
                    if (!checker.isFrameBlock(depth, -halfWidth, rotated)
                            || !checker.isFrameBlock(depth, halfWidth, rotated)) {
                        break;
                    }
                    // Both corners were checked above
                    if (depth >= 3 && isFrameRowComplete(checker, depth, halfWidth - 1, rotated)) {
                        return new Frame(halfWidth * 2 + 1, depth + 1, rotated);
                    }
                }
            }
        }
        return null;
    }

    private static boolean isFrameRowComplete(FrameBlockChecker checker, int depth, int halfWidth, boolean rotated) {
        if (depth != 0 && !checker.isFrameBlock(depth, 0, rotated)) return false;
        for (int offset = 1; offset <= halfWidth; offset++) {
            if (!checker.isFrameBlock(depth, -offset, rotated)
                    || !checker.isFrameBlock(depth, offset, rotated)) {
                return false;
            }
        }
        return true;
    }
}
