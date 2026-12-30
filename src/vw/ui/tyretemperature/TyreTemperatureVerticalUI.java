/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.animation.easing.EasingParams
 *  de.vw.mib.graphics.Color
 *  de.vw.mib.graphics.Color4b
 *  de.vw.mib.graphics.Insets
 *  de.vw.mib.graphics.font.FontAttribs
 *  de.vw.mib.graphics.font.layout.TextLayout
 *  de.vw.mib.graphics.font.spi.layout.GlyphLayout
 *  de.vw.mib.graphics.font.spi.layout.TextLineLayout
 *  de.vw.mib.timer.Invoker
 *  de.vw.mib.timer.Timer
 *  de.vw.mib.widgets.AbstractText
 *  de.vw.mib.widgets.AbstractWidget
 *  de.vw.mib.widgets.Container
 *  de.vw.mib.widgets.TextArea
 *  de.vw.mib.widgets.internal.ServiceManager
 *  de.vw.mib.widgets.models.ViewModel
 *  de.vw.mib.widgets.models.WidgetModel
 *  de.vw.mib.widgets.ui.TextAreaUI
 *  de.vw.mib.widgets.ui.WidgetUI
 */
package vw.ui.tyretemperature;

import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.Color;
import de.vw.mib.graphics.Color4b;
import de.vw.mib.graphics.Insets;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.font.layout.TextLayout;
import de.vw.mib.graphics.font.spi.layout.GlyphLayout;
import de.vw.mib.graphics.font.spi.layout.TextLineLayout;
import de.vw.mib.timer.Invoker;
import de.vw.mib.timer.Timer;
import de.vw.mib.widgets.AbstractText;
import de.vw.mib.widgets.AbstractWidget;
import de.vw.mib.widgets.Container;
import de.vw.mib.widgets.TextArea;
import de.vw.mib.widgets.View;
import de.vw.mib.widgets.internal.ServiceManager;
import de.vw.mib.widgets.models.ViewModel;
import de.vw.mib.widgets.models.WidgetModel;
import de.vw.mib.widgets.ui.TextAreaUI;
import de.vw.mib.widgets.ui.WidgetUI;
import vw.ui.tyretemperature.DisplayPreference;
import vw.ui.tyretemperature.SmartPressure;
import vw.ui.tyretemperature.TyreTemperatureAdapter;
import vw.ui.tyretemperature.TyreTemperatureColor;
import vw.ui.tyretemperature.TyreTemperatureModel;

public final class TyreTemperatureVerticalUI {
    private static final String PREFIX = "VW_TYRE_TEMP_V4_";
    private static final String[] ANCHORS = new String[]{"Container_FL", "Container_FR", "Container_RL", "Container_RR"};
    private static final int UNIT_COLOR = -4669756;
    private static final boolean VM_FULL_REPAINT = "true".equals(System.getProperty("vw.tyre.temp.vm.fullRepaint", "false"));
    private static volatile Binding active;
    private static volatile String status;
    private static Timer timer;
    private static Timer fadeTimer;
    private static boolean queued;
    private static final Object LOCK;
    private static final Runnable REFRESH;
    private static final Runnable FADE;

    private TyreTemperatureVerticalUI() {
    }

    public static String getStatus() {
        return status;
    }

    public static void initialized(View view) {
        try {
            if (!"CAR_MAIN_FZGSTATUS_TIRES_RDKS".equals(view.get_name()) || !(TyreTemperatureVerticalUI.find((AbstractWidget)view, "Container_TirePressures") instanceof Container)) {
                return;
            }
            view.validateLayout();
            Binding binding = TyreTemperatureVerticalUI.attach(view);
            if (binding != null) {
                TyreTemperatureVerticalUI.prime(binding);
                TyreTemperatureAdapter.note("PREPARED view=" + view.get_name() + " layout=REFERENCE_VERTICAL");
            }
        }
        catch (Throwable throwable) {
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    public static void activating(View view) {
        try {
            if (!"CAR_MAIN_FZGSTATUS_TIRES_RDKS".equals(view.get_name()) || !(TyreTemperatureVerticalUI.find((AbstractWidget)view, "Container_TirePressures") instanceof Container)) {
                return;
            }
            view.validateLayout();
            Binding binding = TyreTemperatureVerticalUI.attach(view);
            if (binding == null) {
                return;
            }
            TyreTemperatureVerticalUI.prime(binding);
            TyreTemperatureAdapter.note("BEFORE_ACTIVATE view=" + view.get_name() + " standard_rows_masked=true temperature_primed=true");
        }
        catch (Throwable throwable) {
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    public static void activated(View view) {
        try {
            if (!"CAR_MAIN_FZGSTATUS_TIRES_RDKS".equals(view.get_name()) || !(TyreTemperatureVerticalUI.find((AbstractWidget)view, "Container_TirePressures") instanceof Container)) {
                return;
            }
            view.validateLayout();
            Binding binding = TyreTemperatureVerticalUI.attach(view);
            if (binding == null) {
                return;
            }
            if (active != null && TyreTemperatureVerticalUI.active.view != view) {
                active.hideRequired((AbstractWidget)TyreTemperatureVerticalUI.active.host, 0);
                TyreTemperatureVerticalUI.stopTimers();
            }
            active = binding;
            status = "ACTIVE_VERTICAL";
            TyreTemperatureAdapter.note("ACTIVE view=" + view.get_name() + " layout=REFERENCE_VERTICAL");
            TyreTemperatureVerticalUI.refresh();
            if (timer == null && ServiceManager.timerManager != null && ServiceManager.eventDispatcher != null) {
                timer = ServiceManager.timerManager.createTimer("VW_TYRE_TEMP_V4", 500L, true, REFRESH, (Invoker)ServiceManager.eventDispatcher);
                timer.start();
            }
        }
        catch (Throwable throwable) {
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    public static void deactivated(View view) {
        try {
            Binding binding = active;
            if (binding != null && binding.view == view) {
                active = null;
                SmartPressure.leave();
                TyreTemperatureVerticalUI.stopTimers();
                binding.hideRequired((AbstractWidget)binding.host, 0);
                status = "INACTIVE_OEM_DATA_GROUP";
            }
        }
        catch (Throwable throwable) {
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    private static void prime(Binding binding) {
        binding.ensureAnnotations();
        binding.hideRequired((AbstractWidget)binding.host, 0);
        long l = System.currentTimeMillis();
        TyreTemperatureModel.Snapshot snapshot = TyreTemperatureAdapter.MODEL.snapshot(l);
        for (int i = 0; i < 4; ++i) {
            TyreTemperatureVerticalUI.setText(binding.numbers[i], snapshot.numberText(i));
            TyreTemperatureVerticalUI.setText(binding.units[i], snapshot.unitText());
            binding.numbers[i].set_visible(DisplayPreference.visible(true, binding.home));
            binding.units[i].set_visible(DisplayPreference.visible(snapshot.unitText().length() > 0, binding.home));
            binding.arrange(i, snapshot.unitText().length() > 0);
            binding.setTarget(i, snapshot.valid(i) ? TyreTemperatureColor.forCelsius(snapshot.celsius(i)) : -6248011, l, false);
        }
        binding.paint(l);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void requestRefresh() {
        Object object = LOCK;
        synchronized (object) {
            if (active != null && !queued && ServiceManager.eventDispatcher != null) {
                queued = true;
                try {
                    ServiceManager.eventDispatcher.invoke(REFRESH);
                }
                catch (Throwable throwable) {
                    queued = false;
                    TyreTemperatureAdapter.fault(throwable);
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void refresh() {
        Object object = LOCK;
        synchronized (object) {
            queued = false;
        }
        try {
            object = active;
            if (object == null) {
                return;
            }
            ((Binding)object).ensureAnnotations();
            ((Binding)object).hideRequired((AbstractWidget)((Binding)object).host, 0);
            long l = System.currentTimeMillis();
            TyreTemperatureModel.Snapshot snapshot = TyreTemperatureAdapter.MODEL.snapshot(l);
            boolean bl = ((Binding)object).view.is_activated() && ((Binding)object).view.is_visible() && ((Binding)object).view.areParentsVisible();
            for (int i = 0; i < 4; ++i) {
                TyreTemperatureVerticalUI.setText(((Binding)object).numbers[i], snapshot.numberText(i));
                TyreTemperatureVerticalUI.setText(((Binding)object).units[i], snapshot.unitText());
                ((Binding)object).numbers[i].set_visible(DisplayPreference.visible(bl, ((Binding)object).home));
                ((Binding)object).units[i].set_visible(DisplayPreference.visible(bl && snapshot.unitText().length() > 0, ((Binding)object).home));
                ((Binding)object).arrange(i, snapshot.unitText().length() > 0);
                ((Binding)object).setTarget(i, snapshot.valid(i) ? TyreTemperatureColor.forCelsius(snapshot.celsius(i)) : -6248011, l, bl && snapshot.valid(i));
            }
            SmartPressure.apply(object, ((Binding)object).host, ((Binding)object).numbers, ((Binding)object).units, ((Binding)object).home, bl, l, ((Binding)object).view);
            if (((Binding)object).paint(l)) {
                TyreTemperatureVerticalUI.startFade();
            } else {
                TyreTemperatureVerticalUI.stopFade();
            }
            if (VM_FULL_REPAINT) {
                TyreTemperatureVerticalUI.repaintTree((AbstractWidget)((Binding)object).view);
            }
        }
        catch (Throwable throwable) {
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    private static void setText(TextArea textArea, String string) {
        if (!string.equals(textArea.get_text())) {
            textArea.set_text(string);
        }
    }

    private static void animate() {
        try {
            Binding binding = active;
            if (binding == null || !binding.paint(System.currentTimeMillis())) {
                TyreTemperatureVerticalUI.stopFade();
            }
        }
        catch (Throwable throwable) {
            TyreTemperatureVerticalUI.stopFade();
            TyreTemperatureAdapter.fault(throwable);
        }
    }

    private static void startFade() {
        if (fadeTimer == null && ServiceManager.timerManager != null && ServiceManager.eventDispatcher != null) {
            fadeTimer = ServiceManager.timerManager.createTimer("VW_TYRE_TEMP_V4_FADE", 16L, true, FADE, (Invoker)ServiceManager.eventDispatcher);
            fadeTimer.start();
        }
    }

    private static void stopFade() {
        if (fadeTimer != null) {
            fadeTimer.stop();
            fadeTimer = null;
        }
    }

    private static void stopTimers() {
        TyreTemperatureVerticalUI.stopFade();
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    static void repaintTree(AbstractWidget abstractWidget) {
        if (abstractWidget.is_visible()) {
            abstractWidget.invalidate();
            if (abstractWidget instanceof Container) {
                WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
                for (int i = 0; i < widgetModelArray.length; ++i) {
                    TyreTemperatureVerticalUI.repaintTree((AbstractWidget)widgetModelArray[i]);
                }
            }
            abstractWidget.repaint();
        }
    }

    private static AbstractWidget find(AbstractWidget abstractWidget, String string) {
        if (string.equals(abstractWidget.get_name())) {
            return abstractWidget;
        }
        if (abstractWidget instanceof Container) {
            WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
            for (int i = 0; i < widgetModelArray.length; ++i) {
                AbstractWidget abstractWidget2 = TyreTemperatureVerticalUI.find((AbstractWidget)widgetModelArray[i], string);
                if (abstractWidget2 == null) continue;
                return abstractWidget2;
            }
        }
        return null;
    }

    private static Binding attach(View view) throws Throwable {
        AbstractWidget abstractWidget = TyreTemperatureVerticalUI.find((AbstractWidget)view, "Container_TirePressures");
        return !(abstractWidget instanceof Container) ? null : TyreTemperatureVerticalUI.attachProfile(view, (Container)abstractWidget, false);
    }

    static Binding attachHome(View view, Container container) throws Throwable {
        return TyreTemperatureVerticalUI.attachProfile(view, container, true);
    }

    private static Binding attachProfile(View view, Container container, boolean bl) throws Throwable {
        int n;
        AbstractWidget abstractWidget;
        AbstractWidget abstractWidget2;
        AbstractWidget abstractWidget3;
        String string;
        String string2 = string = bl ? "VW_TYRE_TEMP_V9_HOME_" : PREFIX;
        if (!bl && active != null && TyreTemperatureVerticalUI.active.view == view && TyreTemperatureVerticalUI.active.host == container) {
            active.ensureAnnotations();
            return active;
        }
        TextArea[] textAreaArray = new TextArea[4];
        TextArea[] textAreaArray2 = new TextArea[4];
        AbstractText[] abstractTextArray = new AbstractText[4];
        AbstractText[] abstractTextArray2 = new AbstractText[4];
        int[] nArray = new int[4];
        int n2 = 0;
        for (int i = 0; i < 4; ++i) {
            abstractWidget3 = TyreTemperatureVerticalUI.find((AbstractWidget)container, ANCHORS[i]);
            AbstractWidget abstractWidget4 = abstractWidget3 == null ? null : (abstractWidget2 = TyreTemperatureVerticalUI.find(abstractWidget3, bl ? "Value_" + ANCHORS[i].substring(10) + "_required" : "Value_required"));
            if (abstractWidget2 instanceof AbstractText && ((AbstractText)abstractWidget2).get_font() != null) {
                abstractWidget = TyreTemperatureVerticalUI.find(abstractWidget3, "Value");
                if (abstractWidget instanceof AbstractText && ((AbstractText)abstractWidget).get_font() != null) {
                    abstractTextArray2[i] = (AbstractText)abstractWidget;
                    abstractTextArray[i] = (AbstractText)abstractWidget2;
                    nArray[i] = abstractWidget2.getAbsX() - container.getAbsX() + abstractWidget2.get_width() / 2;
                    textAreaArray[i] = (TextArea)TyreTemperatureVerticalUI.find((AbstractWidget)container, string + "NUMBER_" + i);
                    textAreaArray2[i] = (TextArea)TyreTemperatureVerticalUI.find((AbstractWidget)container, string + "UNIT_" + i);
                    if (textAreaArray[i] == null) {
                        ++n2;
                    }
                    if (textAreaArray2[i] != null) continue;
                    ++n2;
                    continue;
                }
                status = "PRESSURE_FONT_UNAVAILABLE";
                return null;
            }
            status = "REQUIRED_ROW_UNAVAILABLE";
            return null;
        }
        if (n2 == 0) {
            for (int i = 0; i < 4; ++i) {
                TyreTemperatureVerticalUI.initializeLabel((AbstractWidget)textAreaArray[i], view);
                TyreTemperatureVerticalUI.initializeLabel((AbstractWidget)textAreaArray2[i], view);
            }
            return new Binding(view, container, textAreaArray, textAreaArray2, nArray, bl);
        }
        abstractWidget3 = container.getChildren();
        abstractWidget2 = new WidgetModel[((AbstractWidget)abstractWidget3).length + n2];
        System.arraycopy(abstractWidget3, 0, abstractWidget2, 0, ((AbstractWidget)abstractWidget3).length);
        abstractWidget = new AbstractWidget[n2];
        int n3 = 0;
        for (n = 0; n < 4; ++n) {
            AbstractText abstractText = abstractTextArray[n];
            int n4 = abstractText.getAbsX() - container.getAbsX();
            int n5 = abstractText.getAbsY() - container.getAbsY();
            int n6 = abstractTextArray2[n].get_height();
            FontAttribs fontAttribs = new FontAttribs(abstractTextArray2[n].get_font());
            FontAttribs fontAttribs2 = new FontAttribs(abstractTextArray2[n].get_font());
            fontAttribs2.setSize(Math.max(12, fontAttribs.getSize() / 2));
            if (textAreaArray[n] == null) {
                textAreaArray[n] = TyreTemperatureVerticalUI.makeText(string + "NUMBER_" + n, fontAttribs, n4, n5, abstractText.get_width(), n6, -6248011);
                abstractWidget[n3] = textAreaArray[n];
                abstractWidget2[((AbstractWidget)abstractWidget3).length + n3++] = textAreaArray[n];
            }
            if (textAreaArray2[n] == null) {
                textAreaArray2[n] = TyreTemperatureVerticalUI.makeText(string + "UNIT_" + n, fontAttribs2, n4 + 50, n5 + (fontAttribs.getSize() - fontAttribs2.getSize()) * 3 / 10, 28, n6, -4669756);
                abstractWidget[n3] = textAreaArray2[n];
                abstractWidget2[((AbstractWidget)abstractWidget3).length + n3++] = textAreaArray2[n];
            }
            TyreTemperatureAdapter.note("LABEL wheel=" + n + (bl ? " layout=HOME_TILE host=" : " layout=VERTICAL host=") + container.get_name() + " row=" + n4 + ',' + n5 + ',' + abstractText.get_width() + ',' + n6 + " font=" + fontAttribs.getName() + " size=" + fontAttribs.getSize() + " pressure_size=" + abstractTextArray2[n].get_font().getSize() + " unit_size=" + fontAttribs2.getSize() + " unit_color=FFB8BEC4 native_group_lifecycle=true");
        }
        container.setChildren((WidgetModel[])abstractWidget2);
        try {
            for (n = 0; n < 4; ++n) {
                TyreTemperatureVerticalUI.initializeLabel((AbstractWidget)textAreaArray[n], view);
                TyreTemperatureVerticalUI.initializeLabel((AbstractWidget)textAreaArray2[n], view);
            }
            container.invalidate();
            container.repaint();
        }
        catch (Throwable throwable) {
            for (int i = 0; i < ((AbstractWidget)abstractWidget).length; ++i) {
                try {
                    abstractWidget[i].deInit();
                    continue;
                }
                catch (Throwable throwable2) {
                    // empty catch block
                }
            }
            container.setChildren((WidgetModel[])abstractWidget3);
            throw throwable;
        }
        return new Binding(view, container, textAreaArray, textAreaArray2, nArray, bl);
    }

    static void initializeLabel(AbstractWidget abstractWidget, View view) {
        if (abstractWidget.getView() != view) {
            abstractWidget.init((ViewModel)view);
        }
        if (view.is_activated() && !abstractWidget.is_activated()) {
            abstractWidget.activate();
        }
        abstractWidget.invalidate();
        abstractWidget.repaint();
    }

    static TextArea makeText(String string, FontAttribs fontAttribs, int n, int n2, int n3, int n4, int n5) {
        TextArea textArea = new TextArea();
        textArea.init(true, 255, true, new EasingParams[0], false, n4, true, string, 0, new Insets(0, 0, 0, 0), true, n3, n, n2);
        TextAreaUI textAreaUI = new TextAreaUI();
        textAreaUI.setWidget((WidgetModel)textArea);
        textArea.setUI((WidgetUI)textAreaUI);
        textArea.set_font(fontAttribs);
        textArea.set_baselineOffset(0);
        textArea.set_bevelEnabled(0);
        textArea.set_textStylingEnabled(false);
        textArea.set_colorBackground(new Color(new Color4b(0, 0, 0, 0)));
        textArea.set_colorLowerBevel(Color.BLACK);
        textArea.set_colorUpperBevel(Color.BLACK);
        textArea.set_colorsHighlightBackground(new Color[0]);
        textArea.set_colorsHighlightForeground(new Color[0]);
        textArea.set_fontStyles(new int[0]);
        textArea.set_colorForeground(new Color(n5));
        textArea.set_padding(new Insets(0, 0, 0, 0));
        textArea.set_alignmentHorizontal(0);
        textArea.set_alignmentVertical(1);
        textArea.set_lineSpacing(100);
        textArea.set_enabled(true);
        textArea.set_visible(false);
        textArea.set_text("");
        return textArea;
    }

    static int inkWidth(TextArea textArea) {
        int n = textArea.get_text().length() * textArea.get_font().getSize() * 3 / 5;
        TextLayout textLayout = textArea.getTextLayout();
        if (textLayout != null && textLayout.getLineCount() > 0) {
            TextLineLayout textLineLayout = textLayout.getTextLine(0);
            int n2 = Short.MAX_VALUE;
            int n3 = Short.MIN_VALUE;
            for (int i = 0; i < textLineLayout.getGlyphCount(); ++i) {
                GlyphLayout glyphLayout = textLineLayout.getGlyph(i);
                if (glyphLayout.getX() < n2) {
                    n2 = glyphLayout.getX();
                }
                if (glyphLayout.getX() + glyphLayout.getWidth() <= n3) continue;
                n3 = glyphLayout.getX() + glyphLayout.getWidth();
            }
            if (n3 > n2) {
                n = n3 - n2;
            }
        }
        return Math.max(1, n);
    }

    static {
        status = "NOT_VISITED";
        LOCK = new Object();
        REFRESH = new Runnable(){

            public void run() {
                TyreTemperatureVerticalUI.refresh();
            }
        };
        FADE = new Runnable(){

            public void run() {
                TyreTemperatureVerticalUI.animate();
            }
        };
    }

    static final class Binding {
        final View view;
        final Container host;
        final boolean home;
        final TextArea[] numbers;
        final TextArea[] units;
        final int[] centers;
        final int[] from = new int[4];
        final int[] target = new int[4];
        final int[] painted = new int[4];
        final long[] start = new long[4];

        Binding(View view, Container container, TextArea[] textAreaArray, TextArea[] textAreaArray2, int[] nArray, boolean bl) {
            this.home = bl;
            this.view = view;
            this.host = container;
            this.numbers = textAreaArray;
            this.units = textAreaArray2;
            this.centers = nArray;
            for (int i = 0; i < 4; ++i) {
                this.target[i] = -6248011;
                this.from[i] = -6248011;
            }
        }

        AbstractWidget annotation(int n) {
            return n < 4 ? this.numbers[n] : this.units[n - 4];
        }

        void hide() {
            for (int i = 0; i < 8; ++i) {
                this.annotation(i).set_visible(false);
            }
        }

        void ensureAnnotations() {
            int n;
            int n2;
            WidgetModel[] widgetModelArray = this.host.getChildren();
            int n3 = 0;
            for (int i = 0; i < 8; ++i) {
                n2 = 0;
                for (n = 0; n < widgetModelArray.length; ++n) {
                    if (widgetModelArray[n] != this.annotation(i)) continue;
                    n2 = 1;
                    break;
                }
                if (n2 != 0) continue;
                ++n3;
            }
            if (n3 != 0) {
                WidgetModel[] widgetModelArray2 = new WidgetModel[widgetModelArray.length + n3];
                System.arraycopy(widgetModelArray, 0, widgetModelArray2, 0, widgetModelArray.length);
                n2 = widgetModelArray.length;
                for (n = 0; n < 8; ++n) {
                    boolean bl = false;
                    for (int i = 0; i < widgetModelArray.length; ++i) {
                        if (widgetModelArray[i] != this.annotation(n)) continue;
                        bl = true;
                        break;
                    }
                    if (bl) continue;
                    widgetModelArray2[n2++] = this.annotation(n);
                }
                this.host.setChildren(widgetModelArray2);
                for (n = 0; n < 8; ++n) {
                    TyreTemperatureVerticalUI.initializeLabel(this.annotation(n), this.view);
                }
                this.host.invalidate();
                this.host.repaint();
            }
        }

        void hideRequired(AbstractWidget abstractWidget, int n) {
            if (n <= 20) {
                String string = abstractWidget.get_name();
                if ((this.home ? string.startsWith("Value_") && string.endsWith("_required") : "Value_required".equals(string)) && abstractWidget.get_alpha() != 0) {
                    boolean bl = false;
                    SmartPressure.capture(abstractWidget);
                    abstractWidget.set_alpha(0);
                }
                if (abstractWidget instanceof Container) {
                    WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
                    for (int i = 0; i < widgetModelArray.length; ++i) {
                        this.hideRequired((AbstractWidget)widgetModelArray[i], n + 1);
                    }
                }
            }
        }

        void arrange(int n, boolean bl) {
            int n2 = TyreTemperatureVerticalUI.inkWidth(this.numbers[n]);
            int n3 = bl ? TyreTemperatureVerticalUI.inkWidth(this.units[n]) : 0;
            int n4 = this.centers[n] - (n2 + (bl ? 3 + n3 : 0)) / 2;
            if (this.numbers[n].get_x() != n4) {
                this.numbers[n].set_x(n4);
            }
            if (this.units[n].get_x() != n4 + n2 + 3) {
                this.units[n].set_x(n4 + n2 + 3);
            }
            TextLayout textLayout = this.numbers[n].getTextLayout();
            TextLayout textLayout2 = this.units[n].getTextLayout();
            if (bl && textLayout != null && textLayout2 != null && textLayout.getLineCount() > 0 && textLayout2.getLineCount() > 0) {
                int n5 = (this.numbers[n].get_height() - textLayout.getHeight()) / 2 + textLayout.getTextLine(0).getBaseline();
                int n6 = (this.units[n].get_height() - textLayout2.getHeight()) / 2 + textLayout2.getTextLine(0).getBaseline();
                int n7 = this.numbers[n].get_y() + n5 - n6;
                if (this.units[n].get_y() != n7) {
                    this.units[n].set_y(n7);
                }
            }
        }

        void setTarget(int n, int n2, long l, boolean bl) {
            if (n2 != this.target[n] || !bl) {
                this.from[n] = bl && this.target[n] != -6248011 && ServiceManager.timerManager != null ? this.currentColor(n, l) : n2;
                this.target[n] = n2;
                this.start[n] = l;
            }
        }

        int currentColor(int n, long l) {
            long l2 = l - this.start[n];
            return this.from[n] != this.target[n] && l2 >= 0L && l2 < 320L ? TyreTemperatureColor.blend(this.from[n], this.target[n], (double)l2 / 320.0) : this.target[n];
        }

        boolean paint(long l) {
            boolean bl = false;
            boolean bl2 = false;
            for (int i = 0; i < 4; ++i) {
                int n;
                long l2 = l - this.start[i];
                if (l2 < 0L || l2 >= 320L || !this.numbers[i].is_visible()) {
                    this.from[i] = this.target[i];
                }
                if (this.painted[i] != (n = this.currentColor(i, l))) {
                    this.numbers[i].set_colorForeground(new Color(n));
                    this.painted[i] = n;
                    bl2 = true;
                }
                if (this.from[i] == this.target[i]) continue;
                bl = true;
            }
            if (bl2 && VM_FULL_REPAINT) {
                TyreTemperatureVerticalUI.repaintTree((AbstractWidget)this.view);
            }
            return bl;
        }
    }
}
