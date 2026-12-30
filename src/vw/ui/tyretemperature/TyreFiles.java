/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import java.io.File;
import java.io.FileOutputStream;

final class TyreFiles {
    private static final String STORE = System.getProperty("tyre.store", "/persistence/mst2-delphi-mod");
    private static final String STATE = System.getProperty("tyre.state", "/dev/shmem");

    private TyreFiles() {
    }

    static String store(String string) {
        try {
            new File(STORE).mkdirs();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return STORE + "/" + string;
    }

    static void state(String string, String string2) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(STATE + "/" + string);
            try {
                fileOutputStream.write(string2.getBytes());
            }
            finally {
                fileOutputStream.close();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}
