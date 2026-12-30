/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.dsi.ifc.carcomfort.RDKTireDisplayData
 *  org.dsi.ifc.carcomfort.RDKViewOptions
 *  org.dsi.ifc.powermanagement.ClampSignal
 */
package vw.ui.tyretemperature;

import de.vw.mib.widgets.View;
import org.dsi.ifc.carcomfort.RDKTireDisplayData;
import org.dsi.ifc.carcomfort.RDKViewOptions;
import org.dsi.ifc.powermanagement.ClampSignal;
import vw.ui.tyretemperature.SmartPressure;
import vw.ui.tyretemperature.TireMenuBridge;
import vw.ui.tyretemperature.TyreTemperatureAdapter;
import vw.ui.tyretemperature.TyreTemperatureUI;

public final class Hook {
    private Hook() {
    }

    public static void data(RDKTireDisplayData rDKTireDisplayData, int n) {
        try {
            SmartPressure.data(rDKTireDisplayData, n);
            TyreTemperatureAdapter.onData(rDKTireDisplayData, n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void options(RDKViewOptions rDKViewOptions, int n) {
        try {
            TyreTemperatureAdapter.onOptions(rDKViewOptions, n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void clamp(ClampSignal clampSignal, int n) {
        try {
            TyreTemperatureAdapter.onClamp(clampSignal, n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void level(byte by, int n) {
        try {
            SmartPressure.level(by, n);
            TyreTemperatureAdapter.report();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void pressed() {
        try {
            SmartPressure.pressed();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void init(View view) {
        try {
            TyreTemperatureUI.initialized(view);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void activating(View view) {
        try {
            TyreTemperatureUI.activating(view);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void activated(View view) {
        try {
            TyreTemperatureUI.activated(view);
            if ("CAR_SETUP_TIRES_SETTINGS".equals(view.get_name())) {
                TireMenuBridge.attach((Object)view);
            } else if ("CAR_MAIN_FZGSTATUS_TIRES_RDKS".equals(view.get_name())) {
                TyreTemperatureAdapter.report();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void deactivated(View view) {
        try {
            TireMenuBridge.detach((Object)view);
            TyreTemperatureUI.deactivated(view);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}
