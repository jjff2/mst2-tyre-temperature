/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.dsi.ifc.carcomfort.RDKTireDisplayData
 *  org.dsi.ifc.carcomfort.RDKViewOptions
 *  org.dsi.ifc.carcomfort.RDKWheelTemperatures
 *  org.dsi.ifc.global.CarViewOption
 *  org.dsi.ifc.powermanagement.ClampSignal
 */
package vw.ui.tyretemperature;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import org.dsi.ifc.carcomfort.RDKTireDisplayData;
import org.dsi.ifc.carcomfort.RDKViewOptions;
import org.dsi.ifc.carcomfort.RDKWheelTemperatures;
import org.dsi.ifc.global.CarViewOption;
import org.dsi.ifc.powermanagement.ClampSignal;
import vw.ui.tyretemperature.DisplayPreference;
import vw.ui.tyretemperature.RdkCapability;
import vw.ui.tyretemperature.SmartPressure;
import vw.ui.tyretemperature.TyreFiles;
import vw.ui.tyretemperature.TyreTemperatureModel;
import vw.ui.tyretemperature.TyreTemperatureUI;

public final class TyreTemperatureAdapter {
    public static final TyreTemperatureModel MODEL = new TyreTemperatureModel();
    private static boolean faultReported;
    private static int events;
    private static String written;

    private TyreTemperatureAdapter() {
    }

    static void note(String string) {
    }

    public static void onClamp(ClampSignal clampSignal, int n) {
        MODEL.acceptClamp(clampSignal != null && clampSignal.isClamp15(), n);
        TyreTemperatureUI.requestRefresh();
    }

    public static void onOptions(RDKViewOptions rDKViewOptions, int n) {
        RdkCapability.accept(rDKViewOptions, n);
        CarViewOption carViewOption = rDKViewOptions == null ? null : rDKViewOptions.getActualTemperature();
        MODEL.acceptOptions(carViewOption == null ? -1 : carViewOption.getState(), carViewOption == null ? -1 : carViewOption.getReason(), n);
        TyreTemperatureUI.requestRefresh();
        TyreTemperatureAdapter.report();
    }

    public static void onData(RDKTireDisplayData rDKTireDisplayData, int n) {
        RDKWheelTemperatures rDKWheelTemperatures = rDKTireDisplayData == null ? null : rDKTireDisplayData.getWheelTemperatures();
        long l = System.currentTimeMillis();
        if (rDKWheelTemperatures == null) {
            MODEL.acceptData(255, 32768, 32768, 32768, 32768, 32768, 0, l);
        } else {
            MODEL.acceptData(rDKWheelTemperatures.getTemperatureUnit(), rDKWheelTemperatures.getFrontLeft(), rDKWheelTemperatures.getFrontRight(), rDKWheelTemperatures.getRearLeft(), rDKWheelTemperatures.getRearRight(), rDKWheelTemperatures.getSpareWheel(), n, l);
        }
        ++events;
        TyreTemperatureUI.requestRefresh();
        TyreTemperatureAdapter.report();
    }

    static synchronized void report() {
        try {
            int n;
            TyreTemperatureModel.Snapshot snapshot = MODEL.snapshot(System.currentTimeMillis());
            StringBuffer stringBuffer = new StringBuffer("tyre 0.0.111 state=").append(snapshot.stateText()).append(" option=").append(snapshot.featureState).append('/').append(snapshot.featureReason);
            stringBuffer.append(" status=").append(snapshot.updateStatus).append(" unit=").append(snapshot.unit).append(" raw=");
            for (n = 0; n < 4; ++n) {
                stringBuffer.append(n == 0 ? "" : ",").append(snapshot.raw(n));
            }
            stringBuffer.append(" shown=");
            for (n = 0; n < 4; ++n) {
                stringBuffer.append(n == 0 ? "" : ",").append(snapshot.valueText(n));
            }
            stringBuffer.append("\nsystem ").append(RdkCapability.summary()).append(" received=").append(events > 0).append("\nscreen=").append(TyreTemperatureUI.getStatus());
            stringBuffer.append(' ').append(SmartPressure.summary()).append(" enabled=").append(DisplayPreference.enabled()).append('\n');
            String string = stringBuffer.toString();
            if (!string.equals(written)) {
                written = string;
                TyreFiles.state("tyre-temp2.txt", string);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static synchronized void fault(Throwable throwable) {
        if (faultReported) {
            return;
        }
        faultReported = true;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(throwable)).append('\n');
        try {
            StringWriter stringWriter = new StringWriter();
            throwable.printStackTrace(new PrintWriter((Writer)stringWriter, true));
            stringBuffer.append(stringWriter.toString());
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
        TyreFiles.state("tyre-fault.txt", stringBuffer.toString());
    }

    static {
        written = "";
    }
}
