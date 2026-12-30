/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import vw.ui.tyretemperature.TyreFiles;
import vw.ui.tyretemperature.TyreTemperatureAdapter;

public final class DisplayPreference {
    private static DisplayPreference current;
    private final File file;
    private boolean enabled;
    private boolean writing;
    private boolean again;

    public DisplayPreference(File file) {
        this.file = file;
        this.enabled = DisplayPreference.load(file);
    }

    private static boolean load(File file) {
        boolean bl;
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            bl = fileInputStream.read() != 48;
        }
        catch (Throwable throwable) {
            try {
                fileInputStream.close();
                throw throwable;
            }
            catch (Throwable throwable2) {
                return true;
            }
        }
        fileInputStream.close();
        return bl;
    }

    public synchronized boolean get() {
        return this.enabled;
    }

    public synchronized boolean set(boolean bl) {
        if (bl != this.enabled) {
            this.enabled = bl;
            if (this.writing) {
                this.again = true;
            } else {
                this.writing = true;
                Thread thread = new Thread(new Runnable(){

                    public void run() {
                        DisplayPreference.this.store();
                    }
                }, "TYRE_TEMP_SETTING");
                thread.setDaemon(true);
                thread.start();
            }
        }
        return true;
    }

    synchronized boolean idle() {
        return !this.writing;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void store() {
        while (true) {
            Object object;
            boolean bl;
            Object object2 = this;
            synchronized (object2) {
                bl = this.enabled;
                this.again = false;
            }
            object2 = new File(this.file.getPath() + ".tmp");
            try {
                object = new FileOutputStream((File)object2);
                try {
                    ((FileOutputStream)object).write(bl ? 49 : 48);
                    ((OutputStream)object).flush();
                    ((FileOutputStream)object).getFD().sync();
                }
                finally {
                    ((FileOutputStream)object).close();
                }
                if (!((File)object2).renameTo(this.file)) {
                    ((File)object2).delete();
                }
            }
            catch (Throwable throwable) {
                TyreTemperatureAdapter.fault(throwable);
            }
            object = this;
            synchronized (object) {
                if (!this.again) {
                    this.writing = false;
                    return;
                }
            }
        }
    }

    static synchronized DisplayPreference instance() {
        if (current == null) {
            current = new DisplayPreference(new File(TyreFiles.store("tyre-temperature.conf")));
        }
        return current;
    }

    public static boolean enabled() {
        return DisplayPreference.instance().get();
    }

    public static boolean save(boolean bl) {
        return DisplayPreference.instance().set(bl);
    }

    public static int temperatureColor(int n) {
        return n;
    }

    public static boolean visible(boolean bl, boolean bl2) {
        return bl && DisplayPreference.enabled();
    }

    public static boolean baseline(boolean bl) {
        return bl || !DisplayPreference.enabled();
    }
}
