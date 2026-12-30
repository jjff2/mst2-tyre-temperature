/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.widgets.WidgetList
 */
package de.vw.mib.widgets;

import de.vw.mib.widgets.WidgetList;

public final class JFTyreListAccess {
    public static void rebuild(WidgetList widgetList) {
        widgetList.registerListItemChangedHandler(widgetList.getChildren());
        widgetList.validateListImmediately(524294);
        widgetList.performLayout();
        widgetList.validateList();
        widgetList.repaint();
    }
}
