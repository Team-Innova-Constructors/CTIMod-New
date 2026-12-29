package com.hoshino.cti.util;

/** Section-local occupancy masks. Each row stores 16 X positions. */
public final class AluminiumGlassIndex {
    public interface Access {
        // Null means the section contains no aluminium glass.
        AluminiumGlassIndex cti$getGlassIndex();
    }

    private final char[] rows = new char[256];
    private final char[] occupiedZ = new char[16];
    private int occupiedY;

    public void set(int x, int y, int z, boolean present) {
        int row = (y << 4) | z;
        if (present) {
            rows[row] |= 1 << x;
            occupiedZ[y] |= 1 << z;
            occupiedY |= 1 << y;
        } else {
            rows[row] &= ~(1 << x);
            if (rows[row] == 0) occupiedZ[y] &= ~(1 << z);
            if (occupiedZ[y] == 0) occupiedY &= ~(1 << y);
        }
    }

    public boolean isEmpty() {
        return occupiedY == 0;
    }

    private static int mask(int start, int end) {
        return (0xffff << start) & (0xffff >>> (15 - end));
    }

    public int count(int x0, int x1, int y0, int y1, int z0, int z1, int limit) {
        int xs = mask(x0, x1);
        int zs = mask(z0, z1);
        int count = 0;
        for (int ys = occupiedY & mask(y0, y1); ys != 0; ys &= ys - 1) {
            int y = Integer.numberOfTrailingZeros(ys);
            for (int bits = occupiedZ[y] & zs; bits != 0; bits &= bits - 1) {
                int z = Integer.numberOfTrailingZeros(bits);
                count += Integer.bitCount(rows[(y << 4) | z] & xs);
                if (count >= limit) return limit;
            }
        }
        return count;
    }
}
