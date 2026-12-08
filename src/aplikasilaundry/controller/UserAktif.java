package aplikasilaundry.controller;

import aplikasilaundry.model.User;
import aplikasilaundry.view.mainframe;
import java.awt.Component;
import java.awt.Window;
import javax.swing.SwingUtilities;

/**
 * Mengambil user yang sedang login dari mainframe (jendela induk sebuah panel).
 * mainframe menyimpan user di field privat tanpa getter; dibaca di sini lewat reflection
 * agar mainframe tidak perlu diubah. Bila nanti mainframe punya getUser(), cukup ganti isi
 * metode ini.
 */
public final class UserAktif {
    private UserAktif() {
    }

    /** @return user yang login, atau null bila belum ada / tidak terdeteksi */
    public static User dari(Component panel) {
        Window w = SwingUtilities.getWindowAncestor(panel);
        if (w instanceof mainframe) {
            try {
                java.lang.reflect.Field f = mainframe.class.getDeclaredField("user");
                f.setAccessible(true);
                return (User) f.get(w);
            } catch (ReflectiveOperationException ex) {
                return null;
            }
        }
        return null;
    }
}
