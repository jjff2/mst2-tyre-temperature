/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import vw.ui.tyretemperature.DisplayPreference;

public final class TyreTemperatureColor {
    public static final int UNAVAILABLE = -6248011;
    public static final int BLUE = -10439169;
    public static final int GREEN = -10295647;
    public static final int YELLOW = -9369;
    public static final int RED = -36740;
    public static final int FADE_MS = 320;

    private TyreTemperatureColor() {
    }

    public static int forCelsius(double d) {
        if (d < 22.0) {
            return DisplayPreference.temperatureColor(TyreTemperatureColor.around(d, 20.0, -10439169, -10295647));
        }
        return d < 37.0 ? DisplayPreference.temperatureColor(TyreTemperatureColor.around(d, 35.0, -10295647, -9369)) : DisplayPreference.temperatureColor(TyreTemperatureColor.around(d, 50.0, -9369, -36740));
    }

    private static int around(double d, double d2, int n, int n2) {
        return TyreTemperatureColor.blend(n, n2, (d - (d2 - 2.0)) / 4.0);
    }

    static int blend(int n, int n2, double d) {
        if (d <= 0.0) {
            return n;
        }
        if (d >= 1.0) {
            return n2;
        }
        double d2 = d * d * (3.0 - 2.0 * d);
        return 0xFF000000 | TyreTemperatureColor.channel(n, n2, 16, d2) << 16 | TyreTemperatureColor.channel(n, n2, 8, d2) << 8 | TyreTemperatureColor.channel(n, n2, 0, d2);
    }

    private static int channel(int n, int n2, int n3, double d) {
        int n4 = n >> n3 & 0xFF;
        int n5 = n2 >> n3 & 0xFF;
        return (int)((double)n4 + (double)(n5 - n4) * d + 0.5);
    }
}
