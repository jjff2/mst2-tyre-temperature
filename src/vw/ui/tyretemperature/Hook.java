package vw.ui.tyretemperature;
import de.vw.mib.widgets.View;
import org.dsi.ifc.carcomfort.RDKTireDisplayData;
import org.dsi.ifc.carcomfort.RDKViewOptions;
import org.dsi.ifc.carcomfort.RDKWheelTemperatures;
import java.io.FileOutputStream;

/**
 * 原廠 View / HsmTargetCarService 注入點呼叫這裡；全部 try/catch,胎溫出錯也絕不影響原廠畫面與資料。
 * 另外把資料到達情形寫到 /dev/shmem/tyre-temp.txt,方便跑完車 cat 確認(診斷用,不影響顯示)。
 */
public final class Hook {
    private Hook() { }
    static { try { new java.io.File("/persistence/mst2-delphi-mod").mkdirs(); } catch (Throwable t) { } }
    private static int dataEvents, optEvents;
    private static String last = "";

    public static void data(RDKTireDisplayData d, int n) {
        try { TyreTemperatureAdapter.onData(d, n); SmartPressure.data(d, n); } catch (Throwable t) { }
        try {
            dataEvents++;
            StringBuffer s = new StringBuffer("tyre-data events=").append(dataEvents).append(" valid=").append(n);
            RDKWheelTemperatures w = d == null ? null : d.getWheelTemperatures();
            if (w != null) s.append(" unit=").append(w.getTemperatureUnit()).append(" temp=")
                    .append(w.getFrontLeft()).append(',').append(w.getFrontRight()).append(',')
                    .append(w.getRearLeft()).append(',').append(w.getRearRight());
            else s.append(" (no wheel temps in packet)");
            write(s.append('\n').toString());
        } catch (Throwable t) { }
    }
    public static void options(RDKViewOptions o, int n) {
        try { TyreTemperatureAdapter.onOptions(o, n); } catch (Throwable t) { }
        try { optEvents++; } catch (Throwable t) { }
    }
    public static void init(View v) { try { TyreTemperatureVerticalUI.initialized(v); } catch (Throwable t) { } }
    public static void activating(View v) { try { TyreTemperatureVerticalUI.activating(v); } catch (Throwable t) { } }
    public static void activated(View v) { try { TyreTemperatureVerticalUI.activated(v); TireMenuBridge.attach(v); } catch (Throwable t) { } }
    public static void deactivated(View v) { try { TireMenuBridge.detach(v); TyreTemperatureVerticalUI.deactivated(v); } catch (Throwable t) { } }

    private static void write(String text) {
        if (text.equals(last)) return;
        FileOutputStream f = null;
        try { f = new FileOutputStream("/dev/shmem/tyre-temp.txt"); f.write(text.getBytes()); last = text; }
        catch (Throwable t) { }
        finally { if (f != null) try { f.close(); } catch (Throwable t) { } }
    }
}
