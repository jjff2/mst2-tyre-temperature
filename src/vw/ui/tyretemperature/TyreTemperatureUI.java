/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import de.vw.mib.widgets.View;
import vw.ui.tyretemperature.TyreTemperatureVerticalUI;

public final class TyreTemperatureUI {
    static final String PAGE = "CAR_MAIN_FZGSTATUS_TIRES_RDKS";

    private TyreTemperatureUI() {
    }

    public static String getStatus() {
        return TyreTemperatureVerticalUI.getStatus();
    }

    public static void initialized(View view) {
        TyreTemperatureVerticalUI.initialized(view);
    }

    public static void activating(View view) {
        TyreTemperatureVerticalUI.activating(view);
    }

    public static void activated(View view) {
        TyreTemperatureVerticalUI.activated(view);
    }

    public static void deactivated(View view) {
        TyreTemperatureVerticalUI.deactivated(view);
    }

    public static void requestRefresh() {
        TyreTemperatureVerticalUI.requestRefresh();
    }
}
