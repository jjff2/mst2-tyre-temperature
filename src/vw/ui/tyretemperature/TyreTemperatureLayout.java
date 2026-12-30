/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

public final class TyreTemperatureLayout {
    private TyreTemperatureLayout() {
    }

    public static Rect place(Rect rect, boolean bl, Rect[] rectArray, int n, int n2, int n3, int n4, int n5) {
        int n6 = rect.y + (rect.height - n5) / 2;
        for (int n7 = 0; n7 <= 16; n7 = (int)((byte)(n7 + 4))) {
            for (int n8 = 6; n8 <= 22; n8 = (int)((byte)(n8 + 4))) {
                Rect rect2;
                int n9 = bl ? rect.x - n8 - n4 : rect.x + rect.width + n8;
                Rect rect3 = new Rect(n9, n6 - n7, n4, n5);
                if (TyreTemperatureLayout.fits(rect3, rectArray, n, n2, n3)) {
                    return rect3;
                }
                if (n7 == 0 || !TyreTemperatureLayout.fits(rect2 = new Rect(n9, n6 + n7, n4, n5), rectArray, n, n2, n3)) continue;
                return rect2;
            }
        }
        return null;
    }

    private static boolean fits(Rect rect, Rect[] rectArray, int n, int n2, int n3) {
        if (rect.x >= 12 && rect.x + rect.width <= n2 - 12 && rect.y >= 104 && rect.y + rect.height <= n3 - 54) {
            for (int i = 0; i < n; ++i) {
                if (rectArray[i] == null || !rect.overlaps(rectArray[i])) continue;
                return false;
            }
            return true;
        }
        return false;
    }

    public static final class Rect {
        public final int x;
        public final int y;
        public final int width;
        public final int height;

        public Rect(int n, int n2, int n3, int n4) {
            this.x = n;
            this.y = n2;
            this.width = n3;
            this.height = n4;
        }

        public boolean overlaps(Rect rect) {
            return this.x < rect.x + rect.width + 2 && this.x + this.width + 2 > rect.x && this.y < rect.y + rect.height + 2 && this.y + this.height + 2 > rect.y;
        }
    }
}
