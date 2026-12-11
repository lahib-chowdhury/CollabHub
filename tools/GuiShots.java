import collabhub.AppContext;
import collabhub.data.SeedData;
import collabhub.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Launches the GUI under Xvfb and captures screenshots of every screen. */
public class GuiShots {
    static Robot robot;
    static Path outDir;

    public static void main(String[] args) throws Exception {
        Path home = Files.createTempDirectory("collabhub-gui");
        System.setProperty("collabhub.home", home.toString());
        outDir = Paths.get(args.length > 0 ? args[0] : "screenshots");
        Files.createDirectories(outDir);
        Theme.install();
        robot = new Robot();
        AppContext ctx = new AppContext();

        // login screen
        final LoginFrame[] loginHolder = new LoginFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            loginHolder[0] = new LoginFrame(ctx);
            loginHolder[0].setVisible(true);
        });
        LoginFrame login = loginHolder[0];
        pause(900);
        shot(login, "01-login");

        // sign in as demo user through the real UI path
        SwingUtilities.invokeAndWait(() -> {
            try {
                ctx.auth.login(SeedData.DEMO_EMAIL, SeedData.DEMO_PASSWORD);
                login.dispose();
            } catch (Exception e) { throw new RuntimeException(e); }
        });

        final MainFrame[] holder = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            holder[0] = new MainFrame(ctx);
            holder[0].setVisible(true);
        });
        MainFrame frame = holder[0];
        pause(900);
        shot(frame, "02-dashboard");

        String[] pages = {"discover", "projects", "applications", "messages", "profile"};
        String[] names = {"03-discover", "04-myprojects", "05-applications", "06-messages", "07-profile"};
        for (int i = 0; i < pages.length; i++) {
            final String key = pages[i];
            SwingUtilities.invokeAndWait(() -> frame.navigate(key));
            pause(600);
            shot(frame, names[i]);
        }

        // visitor project detail (apply form)
        final ProjectDetailDialog[] dlg = new ProjectDetailDialog[1];
        SwingUtilities.invokeLater(() -> {
            dlg[0] = new ProjectDetailDialog(frame, ctx, ctx.db.project("p-airquality"));
            dlg[0].setVisible(true); // modal: pumps events until disposed
        });
        pause(900);
        shot(dlg[0], "08-project-detail-apply");
        SwingUtilities.invokeAndWait(() -> dlg[0].dispose());

        // owner project detail (manage)
        SwingUtilities.invokeLater(() -> {
            dlg[0] = new ProjectDetailDialog(frame, ctx, ctx.db.project("p-banglanlp"));
            dlg[0].setVisible(true);
        });
        pause(900);
        shot(dlg[0], "09-project-detail-owner");
        SwingUtilities.invokeAndWait(() -> dlg[0].dispose());

        // new project dialog
        final ProjectEditorDialog[] ed = new ProjectEditorDialog[1];
        SwingUtilities.invokeLater(() -> {
            ed[0] = new ProjectEditorDialog(frame, ctx, null);
            ed[0].setVisible(true);
        });
        pause(900);
        shot(ed[0], "10-new-project");
        SwingUtilities.invokeAndWait(() -> ed[0].dispose());

        System.out.println("SCREENSHOTS DONE -> " + outDir.toAbsolutePath());
        System.exit(0);
    }

    static void pause(long ms) throws InterruptedException { Thread.sleep(ms); }

    static void shot(Window w, String name) throws Exception {
        Rectangle bounds = new Rectangle(w.getLocationOnScreen(), w.getSize());
        BufferedImage img = robot.createScreenCapture(bounds);
        javax.imageio.ImageIO.write(img, "png", outDir.resolve(name + ".png").toFile());
        System.out.println("captured " + name);
    }
}
