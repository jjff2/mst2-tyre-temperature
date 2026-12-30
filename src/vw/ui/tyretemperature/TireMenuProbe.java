/*
 * Decompiled with CFR 0.152.
 */
package vw.ui.tyretemperature;

import java.lang.reflect.InvocationTargetException;
import vw.ui.tyretemperature.DisplayPreference;
import vw.ui.tyretemperature.TireMenuBridge;
import vw.ui.tyretemperature.TyreFiles;

final class TireMenuProbe {
    private static String result = "none";
    private static String written = "";

    TireMenuProbe() {
    }

    static void begin(String string) {
    }

    static void note(String string) {
        if (string.startsWith("ATTACHED") || string.startsWith("ALREADY")) {
            result = string;
        }
    }

    static void fail(String string, Throwable throwable) {
        Throwable throwable2 = throwable instanceof InvocationTargetException ? ((InvocationTargetException)throwable).getTargetException() : null;
        result = "FAIL " + string + " " + throwable + (throwable2 == null ? "" : " cause " + throwable2);
    }

    static void finish() {
        String string = "menu2=" + result + " enabled=" + DisplayPreference.enabled() + "\n" + TireMenuBridge.look + "\n";
        if (!string.equals(written)) {
            written = string;
            TyreFiles.state("tyre-menu2.txt", string);
        }
    }
}
