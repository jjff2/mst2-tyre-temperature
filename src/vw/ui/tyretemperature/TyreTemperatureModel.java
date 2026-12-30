/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.api.system.ASLSystemFactory
 */
package vw.ui.tyretemperature;

import de.vw.mib.asl.api.system.ASLSystemFactory;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import vw.ui.tyretemperature.TyreFiles;

public final class TyreTemperatureModel {
    public static final long CACHE_AGE_NOTE_MS = 900000L;
    private static final long SAVE_EVERY_MS = 600000L;
    public static final int INVALID = 32768;
    private final int[] raw = new int[]{32768, 32768, 32768, 32768, 32768};
    private final int[] history = new int[]{32768, 32768, 32768, 32768, 32768};
    private final int[] historyUnit = new int[]{255, 255, 255, 255, 255};
    private int unit = 255;
    private int updateStatus;
    private int featureState = -1;
    private int featureReason = -1;
    private long dataTime;
    private long sequence;
    private long lastSave;
    private long generation;
    private boolean clampKnown;
    private boolean clamp15;
    private boolean dirty;
    private final String cachePath;
    private static final int MAGIC = 1246123057;

    public TyreTemperatureModel() {
        this(TyreFiles.store("tyre-temperature.cache"));
    }

    public TyreTemperatureModel(String string) {
        this.cachePath = string;
        this.load(0);
        this.load(1);
    }

    private static boolean unitOK(int n) {
        return n == 0 || n == 1;
    }

    private static boolean rawOK(int n) {
        return n >= -32767 && n <= Short.MAX_VALUE;
    }

    private static boolean suspect(int n, int n2) {
        return n2 == 0 && n == 127;
    }

    private static boolean rememberOK(int n, int n2, int n3) {
        return TyreTemperatureModel.unitOK(n2) && TyreTemperatureModel.rawOK(n) && !TyreTemperatureModel.suspect(n, n2) && (n3 != 4 || n2 != 0 || n != 195);
    }

    private static int hash(int n, int n2) {
        return n * 31 + n2;
    }

    private File slot(int n) {
        return new File(this.cachePath.concat(n == 0 ? ".0" : ".1"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void load(int n) {
        if (this.cachePath != null) {
            FilterInputStream filterInputStream = null;
            try {
                long l;
                File file = this.slot(n);
                if (file.isFile() && file.length() == 56L && ((DataInputStream)(filterInputStream = new DataInputStream(new FileInputStream(file)))).readInt() == 1246123057 && (l = ((DataInputStream)filterInputStream).readLong()) > this.generation && l >= 1L) {
                    int n2 = TyreTemperatureModel.hash(TyreTemperatureModel.hash(1246123057, (int)(l >>> 32)), (int)l);
                    int[] nArray = new int[5];
                    int[] nArray2 = new int[5];
                    for (int i = 0; i < 5; ++i) {
                        nArray[i] = ((DataInputStream)filterInputStream).readInt();
                        nArray2[i] = ((DataInputStream)filterInputStream).readInt();
                        n2 = TyreTemperatureModel.hash(TyreTemperatureModel.hash(n2, nArray[i]), nArray2[i]);
                        if (nArray[i] == 32768 && nArray2[i] == 255 || TyreTemperatureModel.rememberOK(nArray[i], nArray2[i], i)) continue;
                        return;
                    }
                    if (((DataInputStream)filterInputStream).readInt() == n2 && filterInputStream.read() == -1) {
                        System.arraycopy(nArray, 0, this.history, 0, 5);
                        System.arraycopy(nArray2, 0, this.historyUnit, 0, 5);
                        this.generation = l;
                    }
                }
            }
            catch (Throwable throwable) {
            }
            finally {
                if (filterInputStream != null) {
                    try {
                        filterInputStream.close();
                    }
                    catch (Throwable throwable) {}
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    private void save(long l, boolean bl) {
        block19: {
            if (this.cachePath != null && this.dirty && (bl || this.lastSave == 0L || l < this.lastSave || l - this.lastSave >= 600000L)) {
                FilterOutputStream filterOutputStream;
                block17: {
                    block18: {
                        this.lastSave = l;
                        filterOutputStream = null;
                        long l2 = this.generation + 1L;
                        if (l2 < 1L) break block17;
                        int n = TyreTemperatureModel.hash(TyreTemperatureModel.hash(1246123057, (int)(l2 >>> 32)), (int)l2);
                        filterOutputStream = new DataOutputStream(new FileOutputStream(this.slot((int)(l2 & 1L))));
                        ((DataOutputStream)filterOutputStream).writeInt(1246123057);
                        ((DataOutputStream)filterOutputStream).writeLong(l2);
                        for (int i = 0; i < 5; ++i) {
                            ((DataOutputStream)filterOutputStream).writeInt(this.history[i]);
                            ((DataOutputStream)filterOutputStream).writeInt(this.historyUnit[i]);
                            n = TyreTemperatureModel.hash(TyreTemperatureModel.hash(n, this.history[i]), this.historyUnit[i]);
                        }
                        ((DataOutputStream)filterOutputStream).writeInt(n);
                        filterOutputStream.close();
                        filterOutputStream = null;
                        this.generation = l2;
                        this.dirty = false;
                        if (filterOutputStream == null) break block18;
                        try {
                            filterOutputStream.close();
                        }
                        catch (Throwable throwable) {
                            // empty catch block
                        }
                    }
                    return;
                }
                if (filterOutputStream != null) {
                    try {
                        filterOutputStream.close();
                    }
                    catch (Throwable throwable) {}
                }
                break block19;
                catch (Throwable throwable) {
                    if (filterOutputStream != null) {
                        try {
                            filterOutputStream.close();
                        }
                        catch (Throwable throwable2) {
                            // empty catch block
                        }
                    }
                    return;
                    catch (Throwable throwable3) {
                        if (filterOutputStream != null) {
                            try {
                                filterOutputStream.close();
                            }
                            catch (Throwable throwable4) {
                                // empty catch block
                            }
                        }
                        throw throwable3;
                    }
                }
            }
        }
    }

    static boolean offered(int n, int[] nArray, int n2) {
        if (n == 2) {
            return true;
        }
        if (!TyreTemperatureModel.unitOK(n2)) {
            return false;
        }
        boolean bl = false;
        int n3 = n2 == 0 ? 120 : 248;
        for (int i = 0; i < 4; ++i) {
            if (nArray[i] < -40 || nArray[i] > n3) {
                return false;
            }
            bl |= nArray[i] != 0;
        }
        return bl;
    }

    public synchronized void acceptClamp(boolean bl, int n) {
        if ((n & 0x7F) == 1) {
            boolean bl2 = this.clampKnown && this.clamp15;
            this.clampKnown = true;
            this.clamp15 = bl;
            if (!this.clamp15 && (bl2 || this.dirty)) {
                this.save(System.currentTimeMillis(), true);
            }
        }
    }

    public synchronized void acceptOptions(int n, int n2, int n3) {
        this.featureState = (n3 & 0x7F) == 1 ? n : -1;
        this.featureReason = (n3 & 0x7F) == 1 ? n2 : -1;
    }

    public synchronized void acceptData(int n, int n2, int n3, int n4, int n5, int n6, int n7, long l) {
        this.unit = n;
        this.raw[0] = n2;
        this.raw[1] = n3;
        this.raw[2] = n4;
        this.raw[3] = n5;
        this.raw[4] = n6;
        this.updateStatus = n7 & 0x7F;
        this.dataTime = l;
        ++this.sequence;
        if (this.updateStatus == 1 && TyreTemperatureModel.offered(this.featureState, this.raw, n) && (!this.clampKnown || this.clamp15) && TyreTemperatureModel.unitOK(n) && l > 0L) {
            for (int i = 0; i < 5; ++i) {
                if (!TyreTemperatureModel.rememberOK(this.raw[i], n, i) || this.history[i] == this.raw[i] && this.historyUnit[i] == n) continue;
                this.history[i] = this.raw[i];
                this.historyUnit[i] = n;
                this.dirty = true;
            }
            this.save(l, false);
        }
    }

    public synchronized Snapshot snapshot(long l) {
        int[] nArray = new int[5];
        int[] nArray2 = new int[5];
        int[] nArray3 = new int[5];
        System.arraycopy(this.raw, 0, nArray, 0, 5);
        System.arraycopy(this.history, 0, nArray2, 0, 5);
        System.arraycopy(this.historyUnit, 0, nArray3, 0, 5);
        return new Snapshot(nArray, this.unit, this.updateStatus, this.featureState, this.featureReason, this.dataTime, this.sequence, l, this.clampKnown, this.clamp15, nArray2, nArray3);
    }

    public static final class Snapshot {
        private final int[] values;
        private final int[] history;
        private final int[] historyUnit;
        public final int unit;
        public final int updateStatus;
        public final int featureState;
        public final int featureReason;
        public final long dataTime;
        public final long sequence;
        public final long age;
        public final boolean clampKnown;
        public final boolean clamp15;
        private final int displayUnit;

        Snapshot(int[] nArray, int n, int n2, int n3, int n4, long l, long l2, long l3, boolean bl, boolean bl2) {
            this(nArray, n, n2, n3, n4, l, l2, l3, bl, bl2, new int[]{32768, 32768, 32768, 32768, 32768}, new int[]{255, 255, 255, 255, 255});
        }

        Snapshot(int[] nArray, int n, int n2, int n3, int n4, long l, long l2, long l3, boolean bl, boolean bl2, int[] nArray2, int[] nArray3) {
            this.values = nArray;
            this.unit = n;
            this.updateStatus = n2;
            this.featureState = n3;
            this.featureReason = n4;
            this.dataTime = l;
            this.sequence = l2;
            this.age = l3 - l;
            this.clampKnown = bl;
            this.clamp15 = bl2;
            this.history = nArray2;
            this.historyUnit = nArray3;
            int n5 = n;
            if (!TyreTemperatureModel.unitOK(n5)) {
                for (int i = 0; i < 5; ++i) {
                    if (!TyreTemperatureModel.unitOK(nArray3[i])) continue;
                    n5 = nArray3[i];
                    break;
                }
            }
            this.displayUnit = Snapshot.selectDisplayUnit(n5);
        }

        public int raw(int n) {
            return this.values[n];
        }

        private static double toC(int n, int n2) {
            return n2 == 1 ? ((double)n - 32.0) * 5.0 / 9.0 : (double)n;
        }

        public double celsius(int n) {
            return Snapshot.toC(this.values[n], this.unit);
        }

        private boolean observedStartupPlaceholder() {
            return this.unit == 0 && this.values[0] == 127 && this.values[1] == 127 && this.values[2] == 127 && this.values[3] == 127 && this.values[4] == 195;
        }

        private boolean expired() {
            return this.age > 900000L && this.age < 86400000L;
        }

        private boolean received(int n) {
            return !(this.sequence == 0L || this.updateStatus != 1 || !TyreTemperatureModel.offered(this.featureState, this.values, this.unit) || this.expired() || this.clampKnown && !this.clamp15 || !TyreTemperatureModel.unitOK(this.unit) || !TyreTemperatureModel.rawOK(this.values[n]) || this.observedStartupPlaceholder() || n == 4 && this.unit == 0 && this.values[n] == 195);
        }

        public boolean valid(int n) {
            return this.received(n) && !TyreTemperatureModel.suspect(this.values[n], this.unit);
        }

        public boolean historical(int n) {
            return !this.valid(n) && TyreTemperatureModel.rememberOK(this.history[n], this.historyUnit[n], n);
        }

        public boolean suspect(int n) {
            return this.received(n) && TyreTemperatureModel.suspect(this.values[n], this.unit);
        }

        private static int selectDisplayUnit(int n) {
            try {
                int n2 = ASLSystemFactory.getSystemApi().getTemperatureUnit();
                if (TyreTemperatureModel.unitOK(n2)) {
                    return n2;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return n;
        }

        private int displayNumber(int n, int n2) {
            if (this.displayUnit == n2) {
                return n;
            }
            double d = Snapshot.toC(n, n2);
            return (int)Math.round(this.displayUnit == 1 ? d * 9.0 / 5.0 + 32.0 : d);
        }

        public String numberText(int n) {
            if (this.valid(n)) {
                return Integer.toString(this.displayNumber(this.values[n], this.unit));
            }
            return this.historical(n) ? Integer.toString(this.displayNumber(this.history[n], this.historyUnit[n])) : "--";
        }

        public String unitText() {
            return this.displayUnit == 0 ? "\u00b0C" : (this.displayUnit == 1 ? "\u00b0F" : "");
        }

        public String valueText(int n) {
            return !this.valid(n) && !this.historical(n) ? "--" : this.numberText(n).concat(this.unitText());
        }

        public String labelText(int n) {
            return "\u80ce\u6e29 ".concat(this.valueText(n));
        }

        public String stateText() {
            if (this.sequence == 0L) {
                return "WAITING";
            }
            if (this.clampKnown && !this.clamp15) {
                return "IGNITION_OFF";
            }
            if (!TyreTemperatureModel.offered(this.featureState, this.values, this.unit)) {
                return "FEATURE_UNAVAILABLE";
            }
            if (this.updateStatus != 1) {
                return "DSI_INVALID";
            }
            if (!TyreTemperatureModel.unitOK(this.unit)) {
                return "UNKNOWN_UNIT";
            }
            if (this.observedStartupPlaceholder()) {
                return "STARTUP_PLACEHOLDER";
            }
            return this.expired() ? "RECEIVED_CACHED" : "RECEIVED";
        }
    }
}
