/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.graphics.font.FontAttribs
 *  de.vw.mib.widgets.AbstractText
 *  de.vw.mib.widgets.AbstractWidget
 *  de.vw.mib.widgets.Container
 *  de.vw.mib.widgets.TextArea
 *  de.vw.mib.widgets.models.WidgetModel
 *  org.dsi.ifc.carcomfort.RDKTireDisplayData
 *  org.dsi.ifc.carcomfort.RDKWheelPressures
 *  org.dsi.ifc.carcomfort.RDKWheelStates
 */
package vw.ui.tyretemperature;

import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.widgets.AbstractText;
import de.vw.mib.widgets.AbstractWidget;
import de.vw.mib.widgets.Container;
import de.vw.mib.widgets.TextArea;
import de.vw.mib.widgets.View;
import de.vw.mib.widgets.models.WidgetModel;
import org.dsi.ifc.carcomfort.RDKTireDisplayData;
import org.dsi.ifc.carcomfort.RDKWheelPressures;
import org.dsi.ifc.carcomfort.RDKWheelStates;
import vw.ui.tyretemperature.DisplayPreference;
import vw.ui.tyretemperature.TyreTemperatureAdapter;
import vw.ui.tyretemperature.TyreTemperatureVerticalUI;

public final class SmartPressure {
    private static final AbstractWidget[] seen = new AbstractWidget[64];
    private static final int[] alpha = new int[64];
    private static int next;
    private static int lastLevel;
    private static volatile long changed;
    private static volatile int warnings;
    private static volatile String pressureUnit;
    private static volatile Object active;
    private static TextArea common;
    private static int commonAlpha;
    private static final TextArea[] labels;
    private static final String[] anchors;
    private static final String[] labelNames;
    private static String lastReport;
    private static String unitReason;
    private static int traces;
    private static String lastTrace;
    private static long asked;
    private static int required;
    private static int shows;
    private static final AbstractWidget[] forced;
    private static volatile String rawStates;
    static /* synthetic */ Class class$vw$ui$tyretemperature$SmartPressure;

    private static void release(int n) {
        AbstractWidget abstractWidget = forced[n];
        if (abstractWidget != null) {
            SmartPressure.forced[n] = null;
            abstractWidget.set_visible(false);
            abstractWidget.set_alpha(0);
        }
    }

    private static boolean referenceText(AbstractWidget abstractWidget) {
        if (!(abstractWidget instanceof TextArea)) {
            return false;
        }
        String string = ((TextArea)abstractWidget).get_text();
        if (string == null) {
            return false;
        }
        if ((string = string.trim()).startsWith("(") && string.endsWith(")")) {
            string = string.substring(1, string.length() - 1).trim();
        }
        boolean bl = false;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c >= '0' && c <= '9') {
                if (c == '0') continue;
                bl = true;
                continue;
            }
            if (c == '.' || c == ',' || c == ' ') continue;
            return false;
        }
        return bl;
    }

    public static synchronized void pressed() {
        asked = System.currentTimeMillis();
    }

    private static void show() {
        if (active != null) {
            changed = System.currentTimeMillis();
            ++shows;
            TyreTemperatureVerticalUI.requestRefresh();
        }
    }

    static String summary() {
        return "level=" + lastLevel + " shows=" + shows + " unit=" + unitReason;
    }

    public static synchronized void level(int n, int n2) {
        if ((n2 & 0x7F) == 1 && n >= 1 && n <= 3) {
            long l = System.currentTimeMillis() - asked;
            if (lastLevel != n && (lastLevel != -1 || asked != -1L && l >= 0L && l < 5000L)) {
                SmartPressure.show();
            }
            lastLevel = n;
        }
    }

    private static boolean warning(int n) {
        return n == 2 || n == 3 || n == 4;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void data(RDKTireDisplayData rDKTireDisplayData, int n) {
        try {
            RDKWheelPressures rDKWheelPressures;
            int n2;
            if (rDKTireDisplayData == null || (n & 0x7F) != 1) {
                warnings = 0;
                pressureUnit = null;
                rawStates = "invalid";
                return;
            }
            RDKWheelStates rDKWheelStates = rDKTireDisplayData.getWheelStates();
            int n3 = 0;
            if (rDKWheelStates != null) {
                rawStates = "" + rDKWheelStates.getFrontLeft() + ',' + rDKWheelStates.getFrontRight() + ',' + rDKWheelStates.getRearLeft() + ',' + rDKWheelStates.getRearRight();
                if (SmartPressure.warning(rDKWheelStates.getFrontLeft())) {
                    n3 = (byte)(n3 | 1);
                }
                if (SmartPressure.warning(rDKWheelStates.getFrontRight())) {
                    n3 = (byte)(n3 | 2);
                }
                if (SmartPressure.warning(rDKWheelStates.getRearLeft())) {
                    n3 = (byte)(n3 | 4);
                }
                if (SmartPressure.warning(rDKWheelStates.getRearRight())) {
                    n3 = (byte)(n3 | 8);
                }
            }
            warnings = n3;
            RDKWheelPressures rDKWheelPressures2 = rDKTireDisplayData.getRequiredWheelPressures();
            if (rDKWheelPressures2 != null) {
                int n4 = ((rDKWheelPressures2.getFrontLeft() * 31 + rDKWheelPressures2.getFrontRight()) * 31 + rDKWheelPressures2.getRearLeft()) * 31 + rDKWheelPressures2.getRearRight() & Integer.MAX_VALUE;
                Class clazz = class$vw$ui$tyretemperature$SmartPressure == null ? (class$vw$ui$tyretemperature$SmartPressure = SmartPressure.class$("vw.ui.tyretemperature.SmartPressure")) : class$vw$ui$tyretemperature$SmartPressure;
                synchronized (clazz) {
                    long l = System.currentTimeMillis() - asked;
                    if (required != -1 && required != n4 && asked != -1L && l >= 0L && l < 8000L) {
                        SmartPressure.show();
                    }
                    required = n4;
                }
            }
            int n5 = n2 = (rDKWheelPressures = rDKTireDisplayData.getWheelPressures()) == null ? -1 : rDKWheelPressures.getPressureUnit();
            pressureUnit = n2 == 0 ? "bar" : (n2 == 1 ? "psi" : (n2 == 2 ? "kPa" : null));
        }
        catch (Throwable throwable) {
            warnings = 0;
            pressureUnit = null;
        }
    }

    public static void capture(AbstractWidget abstractWidget) {
        try {
            if (abstractWidget == null || !"Value_required".equals(abstractWidget.get_name())) {
                return;
            }
            int n = abstractWidget.get_alpha();
            if (n <= 0) {
                return;
            }
            for (int i = 0; i < seen.length; ++i) {
                if (seen[i] != abstractWidget) continue;
                SmartPressure.alpha[i] = n;
                return;
            }
            SmartPressure.seen[SmartPressure.next] = abstractWidget;
            SmartPressure.alpha[SmartPressure.next] = n;
            next = (next + 1) % seen.length;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static int saved(AbstractWidget abstractWidget) {
        for (int i = 0; i < seen.length; ++i) {
            if (seen[i] != abstractWidget) continue;
            return alpha[i];
        }
        return 0;
    }

    private static AbstractWidget find(AbstractWidget abstractWidget, String string, int n) {
        WidgetModel[] widgetModelArray;
        if (abstractWidget == null || n > 20) {
            return null;
        }
        if (string.equals(abstractWidget.get_name())) {
            return abstractWidget;
        }
        if (abstractWidget instanceof Container && (widgetModelArray = ((Container)abstractWidget).getChildren()) != null) {
            for (int i = 0; i < widgetModelArray.length; ++i) {
                AbstractWidget abstractWidget2;
                if (!(widgetModelArray[i] instanceof AbstractWidget) || (abstractWidget2 = SmartPressure.find((AbstractWidget)widgetModelArray[i], string, n + 1)) == null) continue;
                return abstractWidget2;
            }
        }
        return null;
    }

    private static int count(AbstractWidget abstractWidget, String string, int n) {
        if (abstractWidget != null && n <= 20) {
            WidgetModel[] widgetModelArray;
            int n2;
            int n3 = n2 = string.equals(abstractWidget.get_name()) ? 1 : 0;
            if (abstractWidget instanceof Container && (widgetModelArray = ((Container)abstractWidget).getChildren()) != null) {
                for (int i = 0; i < widgetModelArray.length; ++i) {
                    if (!(widgetModelArray[i] instanceof AbstractWidget)) continue;
                    n2 += SmartPressure.count((AbstractWidget)widgetModelArray[i], string, n + 1);
                }
            }
            return n2;
        }
        return 0;
    }

    private static void candidates(AbstractWidget abstractWidget, String string, AbstractWidget abstractWidget2, boolean bl, AbstractWidget[] abstractWidgetArray, int[] nArray, int n) {
        if (abstractWidget != null && n <= 20) {
            WidgetModel[] widgetModelArray;
            if (string.equals(abstractWidget.get_name()) && abstractWidget instanceof TextArea && abstractWidget.areParentsVisible() && abstractWidget.getAbsX() == abstractWidget2.getAbsX() && abstractWidget.getAbsY() == abstractWidget2.getAbsY() && (!bl || SmartPressure.shown(abstractWidget))) {
                abstractWidgetArray[0] = abstractWidget;
                nArray[0] = nArray[0] + 1;
            }
            if (abstractWidget instanceof Container && (widgetModelArray = ((Container)abstractWidget).getChildren()) != null) {
                for (int i = 0; i < widgetModelArray.length; ++i) {
                    if (!(widgetModelArray[i] instanceof AbstractWidget)) continue;
                    SmartPressure.candidates((AbstractWidget)widgetModelArray[i], string, abstractWidget2, bl, abstractWidgetArray, nArray, n + 1);
                }
            }
        }
    }

    private static AbstractWidget alternate(View view, AbstractWidget abstractWidget, String string, boolean bl) {
        if (abstractWidget == null) {
            return null;
        }
        AbstractWidget[] abstractWidgetArray = new AbstractWidget[1];
        int[] nArray = new int[1];
        SmartPressure.candidates((AbstractWidget)view, string, abstractWidget, bl, abstractWidgetArray, nArray, 0);
        return nArray[0] == 1 ? abstractWidgetArray[0] : null;
    }

    private static boolean recent(long l, long l2) {
        return l2 >= 0L && l >= l2 && l - l2 < 3000L;
    }

    private static boolean shown(AbstractWidget abstractWidget) {
        return abstractWidget != null && abstractWidget.is_visible() && abstractWidget.areParentsVisible() && abstractWidget.get_alpha() > 0;
    }

    private static void note(String string) {
        if (!string.equals(lastReport)) {
            lastReport = string;
            try {
                TyreTemperatureAdapter.note(string);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private static void restoreUnits() {
        for (int i = 0; i < 4; ++i) {
            if (labels[i] == null) continue;
            try {
                labels[i].set_visible(false);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            SmartPressure.labels[i] = null;
        }
        if (common != null) {
            try {
                common.set_alpha(commonAlpha);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            common = null;
        }
    }

    public static synchronized void leave() {
        active = null;
        changed = -1L;
        for (int i = 0; i < 4; ++i) {
            SmartPressure.release(i);
        }
        SmartPressure.restoreUnits();
    }

    private static boolean validUnit(String string) {
        return "bar".equalsIgnoreCase(string) || "psi".equalsIgnoreCase(string) || "kPa".equalsIgnoreCase(string);
    }

    private static TextArea matchUnit(AbstractWidget abstractWidget, String string, int n, int n2, int n3, TextArea[] textAreaArray, int[] nArray, int n4) {
        if (abstractWidget != null && n4 <= 20) {
            WidgetModel[] widgetModelArray;
            if (abstractWidget instanceof TextArea) {
                widgetModelArray = (WidgetModel[])abstractWidget;
                String string2 = widgetModelArray.get_text();
                String string3 = widgetModelArray.get_name();
                int n5 = widgetModelArray.getAbsX() + widgetModelArray.get_width() / 2;
                if (string2 != null && string.equalsIgnoreCase(string2.trim()) && widgetModelArray.is_visible() && widgetModelArray.areParentsVisible() && n5 > n && n5 < n2 && widgetModelArray.getAbsY() >= n3 && (string3 == null || !string3.startsWith("JF_SP_UNIT_"))) {
                    textAreaArray[0] = widgetModelArray;
                    nArray[0] = nArray[0] + 1;
                }
            }
            if (abstractWidget instanceof Container && (widgetModelArray = ((Container)abstractWidget).getChildren()) != null) {
                for (int i = 0; i < widgetModelArray.length; ++i) {
                    if (!(widgetModelArray[i] instanceof AbstractWidget)) continue;
                    SmartPressure.matchUnit((AbstractWidget)widgetModelArray[i], string, n, n2, n3, textAreaArray, nArray, n4 + 1);
                }
            }
            return textAreaArray[0];
        }
        return null;
    }

    private static boolean pressureUnits(View view, Container container) {
        try {
            TextArea textArea = null;
            String string = pressureUnit;
            AbstractWidget abstractWidget = SmartPressure.find((AbstractWidget)container, anchors[2], 0);
            AbstractWidget abstractWidget2 = SmartPressure.find((AbstractWidget)container, anchors[3], 0);
            if (abstractWidget != null && abstractWidget2 != null) {
                TextArea textArea2;
                int n = abstractWidget.getAbsX() + abstractWidget.get_width();
                int n2 = abstractWidget2.getAbsX();
                int n3 = Math.max(abstractWidget.getAbsY(), abstractWidget2.getAbsY());
                if (SmartPressure.count((AbstractWidget)view, "Label_Unit", 0) == 1) {
                    textArea2 = SmartPressure.find((AbstractWidget)view, "Label_Unit", 0);
                    int n4 = textArea2.getAbsX() + textArea2.get_width() / 2;
                    if (n4 > n && n4 < n2 && textArea2.getAbsY() >= n3) {
                        textArea = textArea2;
                    } else if (textArea2 instanceof TextArea && SmartPressure.validUnit(textArea2.get_text()) && textArea2.getAbsY() >= n3 && n4 > abstractWidget.getAbsX() && n4 < abstractWidget2.getAbsX() + abstractWidget2.get_width()) {
                        textArea = textArea2;
                    }
                }
                if (!(textArea instanceof TextArea) && string != null) {
                    textArea2 = new TextArea[1];
                    int[] nArray = new int[1];
                    SmartPressure.matchUnit((AbstractWidget)view, string, n, n2, n3, (TextArea[])textArea2, nArray, 0);
                    if (nArray[0] == 1) {
                        textArea = textArea2[0];
                    }
                }
                if (!(textArea instanceof TextArea)) {
                    unitReason = "U2";
                    SmartPressure.restoreUnits();
                    return false;
                }
                textArea2 = textArea;
                String string2 = textArea2.get_text();
                if (string2 != null && SmartPressure.validUnit(string2.trim()) && textArea2.is_visible() && textArea2.areParentsVisible()) {
                    int n5;
                    int n6;
                    AbstractWidget abstractWidget3;
                    string2 = string2.trim();
                    if (common != textArea2) {
                        SmartPressure.restoreUnits();
                        if (textArea2.get_alpha() <= 0) {
                            unitReason = "SOURCE_ALPHA_ZERO";
                            return false;
                        }
                        common = textArea2;
                        commonAlpha = textArea2.get_alpha();
                    } else if (textArea2.get_alpha() > 0) {
                        commonAlpha = textArea2.get_alpha();
                    }
                    int[] nArray = new int[4];
                    int[] nArray2 = new int[4];
                    int[] nArray3 = new int[4];
                    int[] nArray4 = new int[4];
                    FontAttribs[] fontAttribsArray = new FontAttribs[4];
                    AbstractWidget[] abstractWidgetArray = new AbstractWidget[4];
                    for (int i = 0; i < 4; ++i) {
                        AbstractWidget abstractWidget4 = SmartPressure.find((AbstractWidget)container, anchors[i], 0);
                        if (SmartPressure.count(abstractWidget4, "Value", 0) != 1) {
                            unitReason = "U4";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        AbstractWidget abstractWidget5 = SmartPressure.find(abstractWidget4, "Value", 0);
                        if (!SmartPressure.shown(abstractWidget5)) {
                            abstractWidget5 = SmartPressure.alternate(view, abstractWidget5, "Value_warning", true);
                        }
                        if (abstractWidget5 instanceof TextArea && SmartPressure.shown(abstractWidget5)) {
                            abstractWidgetArray[i] = abstractWidget5;
                            abstractWidget3 = ((AbstractText)abstractWidget5).get_font();
                            if (abstractWidget3 == null) {
                                unitReason = "U6";
                                SmartPressure.restoreUnits();
                                return false;
                            }
                            fontAttribsArray[i] = new FontAttribs((FontAttribs)abstractWidget3);
                            fontAttribsArray[i].setSize(Math.max(12, abstractWidget3.getSize() / 2));
                            nArray4[i] = Math.max(30, string2.length() * fontAttribsArray[i].getSize() + 4);
                            nArray3[i] = abstractWidget5.get_height();
                            n6 = TyreTemperatureVerticalUI.inkWidth((TextArea)abstractWidget5);
                            if (n6 > abstractWidget5.get_width()) {
                                unitReason = "U7";
                                SmartPressure.restoreUnits();
                                return false;
                            }
                            nArray[i] = abstractWidget5.getAbsX() - container.getAbsX() + (abstractWidget5.get_width() + n6) / 2 + 3;
                            nArray2[i] = abstractWidget5.getAbsY() - container.getAbsY();
                            if (nArray[i] >= 0 && nArray2[i] >= 0 && nArray3[i] > 0 && nArray[i] + nArray4[i] <= container.get_width() && nArray2[i] + nArray3[i] <= container.get_height()) {
                                continue;
                            }
                            unitReason = "U8";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        unitReason = "U5";
                        SmartPressure.restoreUnits();
                        return false;
                    }
                    for (int i = 0; i < 4; ++i) {
                        for (int j = 0; j < 4; ++j) {
                            if (i == j) continue;
                            abstractWidget3 = abstractWidgetArray[j];
                            n6 = abstractWidget3.getAbsX() - container.getAbsX();
                            n5 = abstractWidget3.getAbsY() - container.getAbsY();
                            if (nArray[i] >= n6 + abstractWidget3.get_width() || nArray[i] + nArray4[i] <= n6 || nArray2[i] >= n5 + abstractWidget3.get_height() || nArray2[i] + nArray3[i] <= n5) continue;
                            unitReason = "U9";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                    }
                    WidgetModel[] widgetModelArray = container.getChildren();
                    if (widgetModelArray == null) {
                        unitReason = "U10";
                        SmartPressure.restoreUnits();
                        return false;
                    }
                    int n7 = 0;
                    for (int i = 0; i < 4; ++i) {
                        AbstractWidget abstractWidget6 = SmartPressure.find((AbstractWidget)container, labelNames[i], 0);
                        if (abstractWidget6 != null && !(abstractWidget6 instanceof TextArea)) {
                            unitReason = "U11";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        SmartPressure.labels[i] = (TextArea)abstractWidget6;
                        if (labels[i] != null) continue;
                        SmartPressure.labels[i] = TyreTemperatureVerticalUI.makeText(labelNames[i], fontAttribsArray[i], nArray[i], nArray2[i], nArray4[i], nArray3[i], -1);
                        ++n7;
                    }
                    if (n7 > 0) {
                        WidgetModel[] widgetModelArray2 = new WidgetModel[widgetModelArray.length + n7];
                        System.arraycopy(widgetModelArray, 0, widgetModelArray2, 0, widgetModelArray.length);
                        int n8 = widgetModelArray.length;
                        for (n5 = 0; n5 < 4; ++n5) {
                            boolean bl = false;
                            for (int i = 0; i < widgetModelArray.length; ++i) {
                                if (widgetModelArray[i] != labels[n5]) continue;
                                bl = true;
                            }
                            if (bl) continue;
                            widgetModelArray2[n8++] = labels[n5];
                        }
                        if (n8 != widgetModelArray2.length) {
                            unitReason = "U12";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        container.setChildren(widgetModelArray2);
                        for (n5 = 0; n5 < 4; ++n5) {
                            TyreTemperatureVerticalUI.initializeLabel((AbstractWidget)labels[n5], view);
                        }
                        container.invalidate();
                    }
                    for (int i = 0; i < 4; ++i) {
                        TextArea textArea3 = labels[i];
                        if (SmartPressure.find((AbstractWidget)container, labelNames[i], 0) != textArea3) {
                            unitReason = "U13";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        if (!string2.equals(textArea3.get_text())) {
                            textArea3.set_text(string2);
                        }
                        if (textArea3.getAbsX() - container.getAbsX() != nArray[i]) {
                            textArea3.set_x(nArray[i]);
                        }
                        if (textArea3.getAbsY() - container.getAbsY() != nArray2[i]) {
                            textArea3.set_y(nArray2[i]);
                        }
                        if (TyreTemperatureVerticalUI.inkWidth(textArea3) > textArea3.get_width()) {
                            unitReason = "U14";
                            SmartPressure.restoreUnits();
                            return false;
                        }
                        if (!textArea3.is_visible()) {
                            textArea3.set_visible(true);
                        }
                        if (SmartPressure.shown((AbstractWidget)textArea3)) continue;
                        unitReason = "U15";
                        SmartPressure.restoreUnits();
                        return false;
                    }
                    if (common.get_alpha() != 0) {
                        common.set_alpha(0);
                    }
                    unitReason = "OK";
                    return true;
                }
                unitReason = "U3";
                SmartPressure.restoreUnits();
                return false;
            }
            unitReason = "U1";
            SmartPressure.restoreUnits();
            return false;
        }
        catch (Throwable throwable) {
            unitReason = "U16";
            SmartPressure.restoreUnits();
            return false;
        }
    }

    public static void apply(Object object, Container container, TextArea[] textAreaArray, TextArea[] textAreaArray2, boolean bl, boolean bl2, long l, View view) {
        try {
            int n;
            if (bl || !bl2) {
                SmartPressure.leave();
                return;
            }
            if (active != object) {
                SmartPressure.leave();
                active = object;
            }
            boolean bl3 = SmartPressure.recent(l, changed);
            int n2 = warnings;
            int n3 = 0;
            int n4 = 0;
            for (n = 0; n < 4; ++n) {
                AbstractWidget abstractWidget;
                AbstractWidget abstractWidget2 = SmartPressure.find((AbstractWidget)container, anchors[n], 0);
                boolean bl4 = DisplayPreference.baseline(n2 != 0) || bl3;
                AbstractWidget abstractWidget3 = abstractWidget = SmartPressure.count(abstractWidget2, "Value_required", 0) == 1 ? SmartPressure.find(abstractWidget2, "Value_required", 0) : null;
                if (abstractWidget != null && !abstractWidget.areParentsVisible()) {
                    abstractWidget = SmartPressure.alternate(view, abstractWidget, "Value_required", false);
                }
                if (!(forced[n] == null || forced[n] == abstractWidget && bl4 && SmartPressure.referenceText(abstractWidget))) {
                    SmartPressure.release(n);
                }
                if (!bl4) continue;
                int n5 = SmartPressure.saved(abstractWidget);
                if (abstractWidget == null || !abstractWidget.areParentsVisible()) {
                    n4 |= 1 << n;
                    continue;
                }
                if (!SmartPressure.referenceText(abstractWidget)) {
                    n4 |= 1 << n;
                    continue;
                }
                if (bl4) {
                    if (!abstractWidget.is_visible()) {
                        SmartPressure.forced[n] = abstractWidget;
                        abstractWidget.set_visible(true);
                    }
                    if (n5 <= 0) {
                        n5 = 255;
                    }
                }
                if (n5 > 0 && abstractWidget.is_visible()) {
                    abstractWidget.set_alpha(n5);
                    if (!SmartPressure.shown(abstractWidget)) {
                        n4 |= 1 << n;
                        continue;
                    }
                    textAreaArray[n].set_visible(false);
                    textAreaArray2[n].set_visible(false);
                    n3 |= 1 << n;
                    continue;
                }
                n4 |= 1 << n;
            }
            n = SmartPressure.pressureUnits(view, container) ? 1 : 0;
            SmartPressure.note("SMART_R9 unitMoved=" + (n != 0) + " raw=" + rawStates + " warningMask=" + n2 + " restored=" + n3 + " blocked=" + n4);
        }
        catch (Throwable throwable) {
            SmartPressure.restoreUnits();
        }
    }

    static /* synthetic */ Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError(classNotFoundException.getMessage());
        }
    }

    static {
        lastLevel = -1;
        changed = -1L;
        warnings = 0;
        pressureUnit = null;
        labels = new TextArea[4];
        anchors = new String[]{"Container_FL", "Container_FR", "Container_RL", "Container_RR"};
        labelNames = new String[]{"JF_SP_UNIT_FL", "JF_SP_UNIT_FR", "JF_SP_UNIT_RL", "JF_SP_UNIT_RR"};
        lastReport = "";
        unitReason = "none";
        traces = 0;
        lastTrace = "";
        asked = -1L;
        required = -1;
        forced = new AbstractWidget[4];
        rawStates = "none";
    }
}
