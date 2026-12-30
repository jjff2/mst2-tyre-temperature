/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.dsi.ifc.carcomfort.RDKConfiguration
 *  org.dsi.ifc.carcomfort.RDKViewOptions
 */
package vw.ui.tyretemperature;

import org.dsi.ifc.carcomfort.RDKConfiguration;
import org.dsi.ifc.carcomfort.RDKViewOptions;

public final class RdkCapability {
    private static volatile int systemType = 255;
    private static volatile int temperatureOption = -1;

    private RdkCapability() {
    }

    public static void accept(RDKViewOptions rDKViewOptions, int n) {
        if ((n & 0x7F) == 1 && rDKViewOptions != null) {
            RDKConfiguration rDKConfiguration;
            int n2 = 255;
            int n3 = -1;
            try {
                rDKConfiguration = rDKViewOptions.getConfiguration();
                if (rDKConfiguration != null) {
                    n2 = rDKConfiguration.getSystemType();
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                rDKConfiguration = rDKViewOptions.getActualTemperature();
                if (rDKConfiguration != null) {
                    n3 = rDKConfiguration.getState();
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            temperatureOption = n3;
            systemType = n2;
        }
    }

    public static boolean direct() {
        int n = systemType;
        return n == 1 || n != 0 && (temperatureOption == 1 || temperatureOption == 2);
    }

    public static String summary() {
        return "type=" + systemType + " temperatureOption=" + temperatureOption + " direct=" + RdkCapability.direct();
    }
}
