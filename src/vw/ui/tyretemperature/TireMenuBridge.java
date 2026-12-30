/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.animation.easing.EasingParams
 *  de.vw.mib.graphics.Insets
 *  de.vw.mib.graphics.image.Image
 *  de.vw.mib.timer.Invoker
 *  de.vw.mib.timer.Timer
 *  de.vw.mib.widgets.AbstractWidget
 *  de.vw.mib.widgets.Button
 *  de.vw.mib.widgets.Container
 *  de.vw.mib.widgets.ListItem
 *  de.vw.mib.widgets.StaticImage
 *  de.vw.mib.widgets.TextArea
 *  de.vw.mib.widgets.WidgetList
 *  de.vw.mib.widgets.event.OutEventListener
 *  de.vw.mib.widgets.interfaces.WidgetCloneFactory
 *  de.vw.mib.widgets.interfaces.WidgetCloneable
 *  de.vw.mib.widgets.internal.ServiceManager
 *  de.vw.mib.widgets.models.StaticImageModel
 *  de.vw.mib.widgets.models.ViewModel
 *  de.vw.mib.widgets.models.WidgetModel
 */
package vw.ui.tyretemperature;

import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.Insets;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.timer.Invoker;
import de.vw.mib.timer.Timer;
import de.vw.mib.widgets.AbstractWidget;
import de.vw.mib.widgets.Button;
import de.vw.mib.widgets.Container;
import de.vw.mib.widgets.JFTyreListAccess;
import de.vw.mib.widgets.ListItem;
import de.vw.mib.widgets.StaticImage;
import de.vw.mib.widgets.TextArea;
import de.vw.mib.widgets.WidgetList;
import de.vw.mib.widgets.event.OutEventListener;
import de.vw.mib.widgets.interfaces.WidgetCloneFactory;
import de.vw.mib.widgets.interfaces.WidgetCloneable;
import de.vw.mib.widgets.internal.ServiceManager;
import de.vw.mib.widgets.models.StaticImageModel;
import de.vw.mib.widgets.models.ViewModel;
import de.vw.mib.widgets.models.WidgetModel;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Vector;
import vw.ui.tyretemperature.TireMenuProbe;
import vw.ui.tyretemperature.TireSettingsAction;
import vw.ui.tyretemperature.TyreWords;

public final class TireMenuBridge
implements WidgetCloneFactory {
    private static TireMenuBridge active;
    private static int sweeps;
    private static final String PART = "JFVAG_TyreDisplay_";
    static String look;
    private static int swept;
    private Timer timer;
    private static final String W = "de.vw.mib.widgets.models.";
    private static final String C = "de.vw.mib.widgets.controller.";
    private final Object view;
    private final Object list;
    private final WidgetCloneFactory originalFactory;
    private final Vector rows = new Vector();
    private Object master;
    private boolean live;
    private int nextId = 1047950000;

    private TireMenuBridge(Object object, Object object2, WidgetCloneFactory widgetCloneFactory) {
        this.view = object;
        this.list = object2;
        this.originalFactory = widgetCloneFactory;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void attach(Object object) {
        String string = "view-name";
        boolean bl = false;
        try {
            String string2 = TireMenuBridge.name(object);
            TireMenuProbe.begin(string2);
            if (!"CAR_SETUP_TIRES_SETTINGS".equals(string2)) {
                return;
            }
            bl = true;
            TireMenuProbe.note("TARGET_MATCH");
            string = "existing binding";
            if (active != null) {
                if (TireMenuBridge.active.view == object && TireMenuBridge.indexOf(TireMenuBridge.children(TireMenuBridge.active.list), TireMenuBridge.active.master) >= 0) {
                    active.sync();
                    TireMenuProbe.note("ALREADY_ATTACHED");
                    return;
                }
                active.detach();
                active = null;
            }
            string = "Container_List";
            Object object2 = TireMenuBridge.unique(object, "Container_List");
            string = "List";
            Object object3 = TireMenuBridge.unique(object2, "List");
            if (!(object3 instanceof WidgetList)) {
                throw new IllegalStateException("Not WidgetList: " + object3.getClass().getName());
            }
            string = "factory";
            Object object4 = TireMenuBridge.call(object3, "getWidgetCloneFactory", TireMenuBridge.empty());
            if (!(object4 instanceof WidgetCloneFactory)) {
                throw new IllegalStateException("Missing clone factory");
            }
            TireMenuProbe.note("FACTORY " + object4.getClass().getName());
            TireMenuBridge tireMenuBridge = new TireMenuBridge(object, object3, (WidgetCloneFactory)object4);
            string = "template";
            Object[] objectArray = TireMenuBridge.children(object3);
            Object object5 = null;
            for (int i = 0; i < objectArray.length; ++i) {
                String string3 = TireMenuBridge.name(objectArray[i]);
                TireMenuProbe.note("ROW " + i + " " + string3 + " " + objectArray[i].getClass().getName());
                if (TireMenuBridge.foreign(objectArray[i], null) || !"ListItem_Checkbox_SnowTireWarning".equals(string3)) continue;
                if (object5 != null) {
                    throw new IllegalStateException("Duplicate winter template");
                }
                object5 = objectArray[i];
            }
            if (object5 == null) {
                throw new IllegalStateException("Missing winter template");
            }
            string = "clone";
            tireMenuBridge.master = tireMenuBridge.newRow(object5, "Button_SnowTireWarning");
            tireMenuBridge.live = true;
            active = tireMenuBridge;
            try {
                string = "set factory";
                TireMenuBridge.call(object3, "setWidgetCloneFactory", TireMenuBridge.one(tireMenuBridge));
                string = "append";
                TireMenuBridge.call(object3, "setChildren", TireMenuBridge.one(TireMenuBridge.append(TireMenuBridge.own(objectArray, null), tireMenuBridge.master)));
                string = "activate";
                AbstractWidget abstractWidget = (AbstractWidget)tireMenuBridge.master;
                if (abstractWidget.getView() != object) {
                    abstractWidget.init((ViewModel)object);
                }
                string = "rebuild";
                JFTyreListAccess.rebuild((WidgetList)object3);
                if (!abstractWidget.is_activated()) {
                    abstractWidget.activate();
                }
                tireMenuBridge.sync();
                TireMenuBridge.watch(tireMenuBridge);
                TireMenuProbe.note("ATTACHED count=" + TireMenuBridge.children(object3).length + " present=" + (TireMenuBridge.indexOf(TireMenuBridge.children(object3), tireMenuBridge.master) >= 0) + " removed=" + swept + " items=" + ((WidgetList)object3).get_itemCount() + " on=" + abstractWidget.is_activated() + "/" + ((AbstractWidget)object3).is_activated() + "/" + ((AbstractWidget)object).is_activated());
            }
            catch (Throwable throwable) {
                TireMenuProbe.fail(string, throwable);
                tireMenuBridge.detach();
                active = null;
            }
        }
        catch (Throwable throwable) {
            TireMenuProbe.fail(string, throwable);
            return;
        }
        finally {
            if (bl) {
                TireMenuProbe.finish();
            }
        }
    }

    private static boolean foreign(Object object, Object object2) {
        return object != object2 && object instanceof ListItem && TireMenuBridge.says((AbstractWidget)object, 0);
    }

    private static boolean says(AbstractWidget abstractWidget, int n) {
        if (abstractWidget instanceof TextArea) {
            String string = ((TextArea)abstractWidget).get_text();
            return string != null && (string.indexOf("\u80ce\u6eab") >= 0 || string.indexOf("\u80ce\u6e29") >= 0);
        }
        if (abstractWidget instanceof Container && n < 12) {
            WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
            for (int i = 0; widgetModelArray != null && i < widgetModelArray.length; ++i) {
                if (!(widgetModelArray[i] instanceof AbstractWidget) || !TireMenuBridge.says((AbstractWidget)widgetModelArray[i], n + 1)) continue;
                return true;
            }
        }
        return false;
    }

    private static Object[] own(Object[] objectArray, Object object) {
        for (int i = 0; i < objectArray.length; ++i) {
            if (!TireMenuBridge.foreign(objectArray[i], object)) continue;
            ++swept;
            return TireMenuBridge.own(TireMenuBridge.remove(objectArray, objectArray[i]), object);
        }
        return objectArray;
    }

    private static void watch(final TireMenuBridge tireMenuBridge) {
        sweeps = 0;
        if (ServiceManager.timerManager != null && ServiceManager.eventDispatcher != null) {
            tireMenuBridge.timer = ServiceManager.timerManager.createTimer("TYRE_TEMP_ROW", 400L, true, new Runnable(){

                public void run() {
                    tireMenuBridge.sweep();
                }
            }, (Invoker)ServiceManager.eventDispatcher);
            if (tireMenuBridge.timer != null) {
                tireMenuBridge.timer.start();
            }
        }
    }

    private void sweep() {
        try {
            if (!this.live || active != this || ++sweeps > 25) {
                this.unwatch();
                return;
            }
            Object[] objectArray = TireMenuBridge.children(this.list);
            Object[] objectArray2 = TireMenuBridge.own(objectArray, this.master);
            if (objectArray2.length != objectArray.length) {
                TireMenuBridge.call(this.list, "setChildren", TireMenuBridge.one(objectArray2));
                JFTyreListAccess.rebuild((WidgetList)this.list);
                TireMenuProbe.note("ATTACHED again removed=" + swept);
                TireMenuProbe.finish();
            }
        }
        catch (Throwable throwable) {
            this.unwatch();
            TireMenuProbe.fail("sweep", throwable);
            TireMenuProbe.finish();
        }
    }

    private void unwatch() {
        Timer timer = this.timer;
        this.timer = null;
        if (timer != null) {
            timer.stop();
        }
    }

    public static void detach(Object object) {
        if (active != null && TireMenuBridge.active.view == object) {
            TireMenuBridge tireMenuBridge = active;
            active = null;
            tireMenuBridge.detach();
        }
    }

    private void detach() {
        Object object;
        this.live = false;
        this.unwatch();
        try {
            object = TireMenuBridge.children(this.list);
            Object[] objectArray = TireMenuBridge.remove((Object[])object, this.master);
            if (((Object[])object).length != objectArray.length) {
                TireMenuBridge.call(this.list, "setChildren", TireMenuBridge.one(objectArray));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (TireMenuBridge.call(this.list, "getWidgetCloneFactory", TireMenuBridge.empty()) == this) {
                TireMenuBridge.call(this.list, "setWidgetCloneFactory", TireMenuBridge.one(this.originalFactory));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            JFTyreListAccess.rebuild((WidgetList)this.list);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        while (this.rows.size() > 0) {
            object = (Row)this.rows.elementAt(this.rows.size() - 1);
            this.rows.removeElementAt(this.rows.size() - 1);
            ((Row)object).close();
        }
    }

    public WidgetCloneable createWidgetCloneable(WidgetCloneable widgetCloneable) {
        if (widgetCloneable != this.master) {
            return this.originalFactory.createWidgetCloneable(widgetCloneable);
        }
        if (!this.live) {
            throw new IllegalStateException("Detached tire setting");
        }
        try {
            return (WidgetCloneable)this.newRow(this.master, "JFVAG_TyreTemperature_Checkbox");
        }
        catch (Exception exception) {
            throw new IllegalStateException(exception.toString());
        }
    }

    public void destroyWidgetCloneable(WidgetCloneable widgetCloneable) {
        for (int i = 0; i < this.rows.size(); ++i) {
            Row row = (Row)this.rows.elementAt(i);
            if (row.root != widgetCloneable) continue;
            this.rows.removeElementAt(i);
            row.close();
            return;
        }
        if (widgetCloneable != this.master && !TireMenuBridge.isOwnRow(widgetCloneable)) {
            this.originalFactory.destroyWidgetCloneable(widgetCloneable);
        }
    }

    private static boolean isOwnRow(Object object) {
        try {
            return "JFVAG_TyreTemperature_Display".equals(TireMenuBridge.name(object));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private void sync() {
        for (int i = 0; i < this.rows.size(); ++i) {
            ((Row)this.rows.elementAt(i)).refresh();
        }
    }

    private Object newRow(Object object, String string) throws Exception {
        Object object2;
        Object object3;
        int n;
        Vector vector = new Vector();
        Vector vector2 = new Vector();
        TireMenuBridge.collect(object, vector, vector2);
        Object e = vector2.elementAt(0);
        Object var6_6 = null;
        Object var7_7 = null;
        Object var8_8 = null;
        int n2 = 0;
        int n3 = 0;
        for (n = 0; n < vector.size(); ++n) {
            object3 = vector.elementAt(n);
            object2 = vector2.elementAt(n);
            if (string.equals(TireMenuBridge.name(object3))) {
                if (var6_6 != null) {
                    throw new IllegalStateException("Ambiguous button");
                }
                var6_6 = object2;
            }
            if (TireMenuBridge.type("de.vw.mib.widgets.models.TextAreaModel", object3)) {
                var7_7 = object2;
                ++n2;
                if ("Label".equals(TireMenuBridge.name(object3))) {
                    var8_8 = object2;
                    ++n3;
                }
            }
            TireMenuProbe.note("CLONE " + TireMenuBridge.name(object3) + " " + object3.getClass().getName());
            TireMenuBridge.copy(object3, object2, vector, vector2);
        }
        if (n2 != 1 && n3 == 1) {
            var7_7 = var8_8;
            n2 = 1;
        }
        if (var6_6 != null && n2 == 1 && TireMenuBridge.type("de.vw.mib.widgets.models.ListItemModel", e) && TireMenuBridge.type("de.vw.mib.widgets.models.ButtonModel", var6_6)) {
            for (n = 0; n < vector2.size(); ++n) {
                object3 = vector2.elementAt(n);
                TireMenuBridge.call(object3, "set_targetId", TireMenuBridge.one(new Integer(this.allocateId())));
                TireMenuBridge.call(object3, "set_name", TireMenuBridge.one(PART + TireMenuBridge.base(TireMenuBridge.name(vector.elementAt(n)))));
                TireMenuBridge.call(object3, "enablePropertyChanged", TireMenuBridge.empty());
            }
            TireMenuBridge.call(e, "set_name", TireMenuBridge.one("JFVAG_TyreTemperature_Display"));
            TireMenuBridge.call(var6_6, "set_name", TireMenuBridge.one("JFVAG_TyreTemperature_Checkbox"));
            TireMenuBridge.call(var7_7, "set_text", TireMenuBridge.one(TyreWords.show()));
            TireMenuBridge.set(e, "dynamicIndex", new Integer(0));
            TireMenuBridge.clear(e, "set_subItemRefs");
            TireMenuBridge.clear(e, "set_dummyContentRef");
            TireMenuBridge.clear(e, "set_effectWidgetRefs");
            TireMenuBridge.clear(e, "set_dynamicResizeWidgetRef");
            TireMenuBridge.set(e, "dynamicResizeDirection", new Integer(0));
            TireMenuBridge.clear(e, "set_numberContainerRef");
            TireMenuBridge.clear(e, "set_numberTextRef");
            TireMenuBridge.set(e, "activatedIndex", new Integer(-1));
            TireMenuBridge.set(e, "selectable", Boolean.TRUE);
            TireMenuBridge.set(e, "draggable", Boolean.FALSE);
            TireMenuBridge.set(e, "lockable", Boolean.FALSE);
            Object object4 = Array.newInstance(Class.forName("de.vw.mib.widgets.models.AbstractButtonModel"), 1);
            Array.set(object4, 0, var6_6);
            TireMenuBridge.call(e, "set_selectedButtonRefs", TireMenuBridge.one(object4));
            TireMenuBridge.call(e, "set_activatedButtonRefs", TireMenuBridge.one(Array.newInstance(object4.getClass().getComponentType(), 0)));
            object3 = TireMenuBridge.controller(e, "DefaultListItemController");
            TireMenuBridge.map(object3, "buttonReleased");
            object2 = TireMenuBridge.controller(var6_6, "DefaultPushButtonController");
            TireMenuBridge.map(object2, "released");
            TireMenuBridge.set(e, "visible", Boolean.TRUE);
            TireMenuBridge.set(e, "enabled", Boolean.TRUE);
            TireMenuBridge.set(var6_6, "visible", Boolean.TRUE);
            TireMenuBridge.set(var6_6, "enabled", Boolean.TRUE);
            TireMenuBridge.set(var6_6, "predictiveActivation", Boolean.FALSE);
            TireMenuBridge.set(var6_6, "buttonMode", new Integer(0));
            Row row = new Row(e, var6_6, object2, var7_7);
            this.rows.addElement(row);
            return e;
        }
        throw new IllegalStateException("Unexpected checkbox template");
    }

    private int allocateId() throws Exception {
        while (TireMenuBridge.hasId(this.view, this.nextId)) {
            ++this.nextId;
        }
        return this.nextId++;
    }

    private static boolean hasId(Object object, int n) throws Exception {
        if ((Integer)TireMenuBridge.call(object, "get_targetId", TireMenuBridge.empty()) == n) {
            return true;
        }
        Object[] objectArray = TireMenuBridge.children(object);
        for (int i = 0; i < objectArray.length; ++i) {
            if (!TireMenuBridge.hasId(objectArray[i], n)) continue;
            return true;
        }
        return false;
    }

    private static void collect(Object object, Vector vector, Vector vector2) throws Exception {
        Object[] objectArray;
        if (TireMenuBridge.index(vector, object) >= 0) {
            throw new IllegalStateException("Shared widget tree");
        }
        Object obj = object.getClass().newInstance();
        if (obj instanceof AbstractWidget && object instanceof AbstractWidget) {
            objectArray = (Object[])object;
            ((AbstractWidget)obj).init(true, 255, true, new EasingParams[0], true, objectArray.get_height(), false, "", 0, new Insets(), true, objectArray.get_width(), objectArray.get_x(), objectArray.get_y());
        }
        TireMenuBridge.call(obj, "disablePropertyChanged", TireMenuBridge.empty());
        vector.addElement(object);
        vector2.addElement(obj);
        objectArray = TireMenuBridge.children(object);
        for (int i = 0; i < objectArray.length; ++i) {
            TireMenuBridge.collect(objectArray[i], vector, vector2);
        }
    }

    private static int indexOf(Object[] objectArray, Object object) {
        for (int i = 0; i < objectArray.length; ++i) {
            if (objectArray[i] != object) continue;
            return i;
        }
        return -1;
    }

    private static int index(Vector vector, Object object) {
        for (int i = 0; i < vector.size(); ++i) {
            if (vector.elementAt(i) != object) continue;
            return i;
        }
        return -1;
    }

    private static void copy(Object object, Object object2, Vector vector, Vector vector2) throws Exception {
        Object object3;
        Method[] methodArray = object.getClass().getMethods();
        for (int i = 0; i < methodArray.length; ++i) {
            Method method;
            String string;
            int n;
            object3 = methodArray[i];
            String string2 = ((Method)object3).getName();
            int n2 = string2.startsWith("get_") ? 4 : (n = string2.startsWith("is_") ? 3 : 0);
            if (n == 0 || ((Method)object3).getParameterTypes().length != 0 || (string = string2.substring(n)).equals("name") || string.equals("targetId") || string.equals("activated") || string.equals("parent") || string.equals("view") || string.equals("selected") || string.equals("dynamicIndex") || string.equals("existenceFlags") || string.equals("subItemRefs") || string.equals("activatedIndex")) continue;
            try {
                method = object2.getClass().getMethod("set_" + string, ((Method)object3).getReturnType());
            }
            catch (NoSuchMethodException noSuchMethodException) {
                continue;
            }
            Object object4 = ((Method)object3).invoke(object, TireMenuBridge.empty());
            try {
                method.invoke(object2, TireMenuBridge.one(TireMenuBridge.remap(object4, vector, vector2)));
                continue;
            }
            catch (Exception exception) {
                TireMenuProbe.fail("copy " + TireMenuBridge.name(object) + " " + string, exception);
                throw exception;
            }
        }
        Object object5 = TireMenuBridge.call(object, "getUI", TireMenuBridge.empty());
        if (object5 != null) {
            object3 = object5.getClass().newInstance();
            TireMenuBridge.call(object2, "setUI", TireMenuBridge.one(object3));
            TireMenuBridge.call(object3, "setWidget", TireMenuBridge.one(object2));
        }
        if (TireMenuBridge.type("de.vw.mib.widgets.models.ContainerModel", object)) {
            object3 = TireMenuBridge.call(object, "getChildren", TireMenuBridge.empty());
            TireMenuBridge.call(object2, "setChildren", TireMenuBridge.one(TireMenuBridge.remap(object3, vector, vector2)));
        }
    }

    private static Object remap(Object object, Vector vector, Vector vector2) throws Exception {
        if (object == null) {
            return null;
        }
        if (TireMenuBridge.type("de.vw.mib.widgets.models.WidgetModel", object)) {
            int n = TireMenuBridge.index(vector, object);
            return n < 0 ? null : vector2.elementAt(n);
        }
        if (!object.getClass().isArray()) {
            return object;
        }
        int n = Array.getLength(object);
        Object object2 = Array.newInstance(object.getClass().getComponentType(), n);
        for (int i = 0; i < n; ++i) {
            Array.set(object2, i, TireMenuBridge.remap(Array.get(object, i), vector, vector2));
        }
        return object2;
    }

    private static Object controller(Object object, String string) throws Exception {
        Object obj = Class.forName(C + string).newInstance();
        TireMenuBridge.call(object, "setController", TireMenuBridge.one(obj));
        TireMenuBridge.call(obj, "setWidget", TireMenuBridge.one(object));
        return obj;
    }

    private static void map(Object object, String string) throws Exception {
        TireMenuBridge.call(object, "setOutEventMapping", new Object[]{string, new Integer(-1)});
    }

    private static void set(Object object, String string, Object object2) throws Exception {
        TireMenuBridge.call(object, "set_" + string, TireMenuBridge.one(object2));
    }

    private static void clear(Object object, String string) throws Exception {
        TireMenuBridge.call(object, string, TireMenuBridge.one(null));
    }

    private static String name(Object object) throws Exception {
        return (String)TireMenuBridge.call(object, "get_name", TireMenuBridge.empty());
    }

    private static Object unique(Object object, String string) throws Exception {
        Vector vector = new Vector();
        TireMenuBridge.find(object, string, vector);
        if (vector.size() != 1) {
            throw new IllegalStateException(string);
        }
        return vector.elementAt(0);
    }

    private static void find(Object object, String string, Vector vector) throws Exception {
        if (string.equals(TireMenuBridge.name(object))) {
            vector.addElement(object);
        }
        Object[] objectArray = TireMenuBridge.children(object);
        for (int i = 0; i < objectArray.length; ++i) {
            TireMenuBridge.find(objectArray[i], string, vector);
        }
    }

    private static Object[] children(Object object) throws Exception {
        if (!TireMenuBridge.type("de.vw.mib.widgets.models.ContainerModel", object)) {
            return new Object[0];
        }
        Object[] objectArray = (Object[])TireMenuBridge.call(object, "getChildren", TireMenuBridge.empty());
        return objectArray == null ? new Object[]{} : objectArray;
    }

    private static Object[] append(Object[] objectArray, Object object) {
        Object[] objectArray2 = (Object[])Array.newInstance(objectArray.getClass().getComponentType(), objectArray.length + 1);
        System.arraycopy(objectArray, 0, objectArray2, 0, objectArray.length);
        objectArray2[objectArray.length] = object;
        return objectArray2;
    }

    private static Object[] remove(Object[] objectArray, Object object) {
        int n = 0;
        for (int i = 0; i < objectArray.length; ++i) {
            if (objectArray[i] == object) continue;
            ++n;
        }
        Object[] objectArray2 = (Object[])Array.newInstance(objectArray.getClass().getComponentType(), n);
        n = 0;
        for (int i = 0; i < objectArray.length; ++i) {
            if (objectArray[i] == object) continue;
            objectArray2[n++] = objectArray[i];
        }
        return objectArray2;
    }

    private static boolean type(String string, Object object) throws Exception {
        return object != null && Class.forName(string).isInstance(object);
    }

    private static Object[] empty() {
        return new Object[0];
    }

    private static Object[] one(Object object) {
        return new Object[]{object};
    }

    private static Object call(Object object, String string, Object[] objectArray) throws Exception {
        Method[] methodArray = object.getClass().getMethods();
        Method method = null;
        for (int i = 0; i < methodArray.length; ++i) {
            Class[] classArray;
            Method method2 = methodArray[i];
            if (!string.equals(method2.getName()) || (classArray = method2.getParameterTypes()).length != objectArray.length) continue;
            boolean bl = true;
            for (int j = 0; j < classArray.length; ++j) {
                if (TireMenuBridge.accept(classArray[j], objectArray[j])) continue;
                bl = false;
            }
            if (!bl) continue;
            if (method != null && !TireMenuBridge.same(method.getParameterTypes(), classArray) && !TireMenuBridge.moreSpecific(classArray, method.getParameterTypes())) {
                if (TireMenuBridge.moreSpecific(method.getParameterTypes(), classArray)) continue;
                throw new IllegalStateException("Ambiguous method " + string);
            }
            method = method2;
        }
        if (method == null) {
            throw new NoSuchMethodException(string);
        }
        return method.invoke(object, objectArray);
    }

    private static boolean moreSpecific(Class[] classArray, Class[] classArray2) {
        boolean bl = false;
        for (int i = 0; i < classArray.length; ++i) {
            if (classArray[i] == classArray2[i]) continue;
            if (!classArray2[i].isAssignableFrom(classArray[i])) {
                return false;
            }
            bl = true;
        }
        return bl;
    }

    private static boolean same(Class[] classArray, Class[] classArray2) {
        if (classArray.length != classArray2.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (classArray[i] == classArray2[i]) continue;
            return false;
        }
        return true;
    }

    private static boolean accept(Class clazz, Object object) {
        if (object == null) {
            return !clazz.isPrimitive();
        }
        return clazz.isInstance(object) ? true : clazz == Integer.TYPE && object instanceof Integer || clazz == Boolean.TYPE && object instanceof Boolean;
    }

    private static String base(String string) {
        return string == null ? "" : (string.startsWith(PART) ? string.substring(PART.length()) : string);
    }

    private static String id(Image image) {
        try {
            return image == null ? "null" : String.valueOf(image.getCurrentImage().getImageId());
        }
        catch (Throwable throwable) {
            return "?";
        }
    }

    private static String ids(Image[] imageArray) {
        if (imageArray == null) {
            return "none";
        }
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < imageArray.length; ++i) {
            stringBuffer.append(i == 0 ? "" : ",").append(TireMenuBridge.id(imageArray[i]));
        }
        return stringBuffer.toString();
    }

    private static String parts(AbstractWidget abstractWidget, int n) {
        String string = TireMenuBridge.base(abstractWidget.get_name());
        StringBuffer stringBuffer = new StringBuffer(string).append(abstractWidget.is_visible() ? "" : "(hidden)");
        if (abstractWidget instanceof StaticImage) {
            stringBuffer.append('=').append(TireMenuBridge.id(((StaticImage)abstractWidget).get_image()));
        }
        if (abstractWidget instanceof Container && n < 6) {
            stringBuffer.append('[');
            WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
            for (int i = 0; widgetModelArray != null && i < widgetModelArray.length; ++i) {
                if (!(widgetModelArray[i] instanceof AbstractWidget)) continue;
                stringBuffer.append(i == 0 ? "" : " ").append(TireMenuBridge.parts((AbstractWidget)widgetModelArray[i], n + 1));
            }
            stringBuffer.append(']');
        }
        return stringBuffer.toString();
    }

    static {
        look = "";
    }

    private final class Row
    implements TireSettingsAction.Row,
    OutEventListener {
        final Object root;
        final Object button;
        final Object controller;
        final TireSettingsAction action;
        final TextArea text;
        boolean valid = true;

        Row(Object object, Object object2, Object object3, TextArea textArea) throws Exception {
            this.text = textArea;
            this.root = object;
            this.button = object2;
            this.controller = object3;
            this.action = new TireSettingsAction(this);
            TireMenuBridge.call(object3, "addOutEventListener", TireMenuBridge.one(this));
        }

        public void checked(boolean bl) {
            if (!(this.button instanceof Button)) {
                return;
            }
            Button button = (Button)this.button;
            StaticImage staticImage = this.icon(button);
            Image[] imageArray = button.get_imagesState();
            button.set_selected(false);
            button.setActivatedInternal(!bl);
            Image image = this.pick(imageArray, button.get_state(), !bl);
            button.setActivatedInternal(bl);
            Image image2 = this.pick(imageArray, button.get_state(), bl);
            String string = "none";
            if (staticImage != null && image2 != null && !image2.equals((Object)image)) {
                string = "state";
                if (!image2.equals((Object)staticImage.get_image())) {
                    staticImage.set_image(image2);
                    string = "set";
                }
            }
            button.repaint();
            look = "tick=" + bl + " st=" + button.get_state() + " how=" + string + " icon=" + (staticImage == null ? "none" : TireMenuBridge.base(staticImage.get_name()) + ":" + TireMenuBridge.id(staticImage.get_image())) + " images=" + TireMenuBridge.ids(imageArray) + " second=" + TireMenuBridge.ids(button.get_imagesStateSecondary()) + " inter=" + button.is_interactive() + " parts=" + TireMenuBridge.parts((AbstractWidget)button, 0);
        }

        private Image pick(Image[] imageArray, int n, boolean bl) {
            int n2;
            int n3 = imageArray == null ? -1 : (imageArray.length == 2 ? (bl ? 1 : 0) : (n2 = n));
            return n2 >= 0 && n2 < (imageArray == null ? 0 : imageArray.length) ? imageArray[n2] : null;
        }

        private StaticImage icon(Button button) {
            StaticImageModel staticImageModel = button.get_imageStateRef();
            return staticImageModel instanceof StaticImage ? (StaticImage)staticImageModel : this.named((AbstractWidget)button, 0);
        }

        private StaticImage named(AbstractWidget abstractWidget, int n) {
            if (abstractWidget instanceof StaticImage && (TireMenuBridge.base(abstractWidget.get_name()).equals("CheckboxIcon") || TireMenuBridge.base(abstractWidget.get_name()).equals("Icon_Checkbox"))) {
                return (StaticImage)abstractWidget;
            }
            if (abstractWidget instanceof Container && n < 8) {
                WidgetModel[] widgetModelArray = ((Container)abstractWidget).getChildren();
                for (int i = 0; widgetModelArray != null && i < widgetModelArray.length; ++i) {
                    StaticImage staticImage;
                    StaticImage staticImage2 = staticImage = widgetModelArray[i] instanceof AbstractWidget ? this.named((AbstractWidget)widgetModelArray[i], n + 1) : null;
                    if (staticImage == null) continue;
                    return staticImage;
                }
            }
            return null;
        }

        void refresh() {
            try {
                String string = TyreWords.show();
                if (this.text != null && !string.equals(this.text.get_text())) {
                    this.text.set_text(string);
                }
                this.action.refresh();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }

        void close() {
            this.valid = false;
            try {
                TireMenuBridge.call(this.controller, "removeOutEventListener", TireMenuBridge.one(this));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }

        public void outHMIEventFired(String string) {
            if (this.valid && TireMenuBridge.this.live && "released".equals(string)) {
                try {
                    this.action.release();
                }
                catch (Throwable throwable) {
                }
                finally {
                    TireMenuBridge.this.sync();
                }
            }
        }

        public void outIntegerEventFired(String string, int n) {
        }

        public void outBooleanEventFired(String string, boolean bl) {
        }

        public void outStringEventFired(String string, String string2) {
        }

        public void outPointEventFired(String string, int n, int n2, int n3, int n4) {
        }

        public void outListItemEventFired(String string, int n, int n2, int n3, int n4, String string2, long l) {
        }

        public void outSpellerEventFired(String string, String string2, int n, int n2, int n3) {
        }
    }
}
