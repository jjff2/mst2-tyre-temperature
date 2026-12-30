/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.configuration.ConfigurationManager
 *  de.vw.mib.widgets.internal.ServiceManager
 */
package vw.ui.tyretemperature;

import de.vw.mib.configuration.ConfigurationManager;
import de.vw.mib.widgets.internal.ServiceManager;

final class TyreWords {
    private static final String[][] SHOW = new String[][]{{"en", "Show tyre temperature"}, {"zh_tw", "\u986f\u793a\u80ce\u6eab"}, {"zh_cn", "\u663e\u793a\u80ce\u6e29"}, {"ja", "\u30bf\u30a4\u30e4\u6e29\u5ea6\u3092\u8868\u793a"}, {"ko", "\ud0c0\uc774\uc5b4 \uc628\ub3c4 \ud45c\uc2dc"}, {"de", "Reifentemperatur anzeigen"}, {"fr", "Afficher la temp\u00e9rature des pneus"}, {"es", "Mostrar temperatura de neum\u00e1ticos"}, {"it", "Mostra temperatura pneumatici"}, {"pt", "Mostrar temperatura dos pneus"}, {"pt_br", "Mostrar temperatura dos pneus"}, {"nl", "Bandentemperatuur tonen"}, {"ru", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0442\u0435\u043c\u043f\u0435\u0440\u0430\u0442\u0443\u0440\u0443 \u0448\u0438\u043d"}, {"uk", "\u041f\u043e\u043a\u0430\u0437\u0443\u0432\u0430\u0442\u0438 \u0442\u0435\u043c\u043f\u0435\u0440\u0430\u0442\u0443\u0440\u0443 \u0448\u0438\u043d"}, {"cs", "Zobrazit teplotu pneumatik"}, {"sk", "Zobrazi\u0165 teplotu pneumat\u00edk"}, {"pl", "Poka\u017c temperatur\u0119 opon"}, {"sv", "Visa d\u00e4cktemperatur"}, {"da", "Vis d\u00e6ktemperatur"}, {"nb", "Vis dekktemperatur"}, {"fi", "N\u00e4yt\u00e4 renkaiden l\u00e4mp\u00f6tila"}, {"hu", "Gumih\u0151m\u00e9rs\u00e9klet kijelz\u00e9se"}, {"ro", "Afi\u0219are temperatur\u0103 anvelope"}, {"tr", "Lastik s\u0131cakl\u0131\u011f\u0131n\u0131 g\u00f6ster"}, {"el", "\u0395\u03bc\u03c6\u03ac\u03bd\u03b9\u03c3\u03b7 \u03b8\u03b5\u03c1\u03bc\u03bf\u03ba\u03c1\u03b1\u03c3\u03af\u03b1\u03c2 \u03b5\u03bb\u03b1\u03c3\u03c4\u03b9\u03ba\u03ce\u03bd"}, {"hr", "Prika\u017ei temperaturu guma"}, {"sl", "Prika\u017ei temperaturo pnevmatik"}, {"th", "\u0e41\u0e2a\u0e14\u0e07\u0e2d\u0e38\u0e13\u0e2b\u0e20\u0e39\u0e21\u0e34\u0e22\u0e32\u0e07"}, {"id", "Tampilkan suhu ban"}};

    private TyreWords() {
    }

    static String show() {
        try {
            ConfigurationManager configurationManager = ServiceManager.configurationManager;
            return TyreWords.show(configurationManager == null ? null : configurationManager.getCurrentGuiLanguage());
        }
        catch (RuntimeException runtimeException) {
            return TyreWords.show(null);
        }
    }

    static String show(String string) {
        int n;
        String string2;
        String string3 = string2 = string == null ? "" : string.replace('-', '_').toLowerCase();
        if (string2.startsWith("zh")) {
            string3 = string2.indexOf("cn") >= 0 || string2.indexOf("hans") >= 0 || string2.indexOf("sg") >= 0 ? "zh_cn" : "zh_tw";
        } else if (!string2.startsWith("pt_br")) {
            n = string2.indexOf(95);
            String string4 = string3 = n > 0 ? string2.substring(0, n) : string2;
            if (string3.equals("no") || string3.equals("nn")) {
                string3 = "nb";
            }
            if (string3.equals("in")) {
                string3 = "id";
            }
        }
        for (n = 0; n < SHOW.length; ++n) {
            if (!SHOW[n][0].equals(string3) && (!string3.startsWith("pt_br") || !SHOW[n][0].equals("pt_br"))) continue;
            return SHOW[n][1];
        }
        return SHOW[0][1];
    }
}
