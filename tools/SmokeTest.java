import collabhub.AppContext;
import collabhub.data.DataStore;
import collabhub.data.SeedData;
import collabhub.model.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Headless logic test: auth, publishing, search, applications, chat, persistence. */
public class SmokeTest {
    static int passed = 0;

    static void check(boolean cond, String what) {
        if (!cond) throw new AssertionError("FAIL: " + what);
        passed++;
        System.out.println("  ok - " + what);
    }

    public static void main(String[] args) throws Exception {
        Path home = Files.createTempDirectory("collabhub-test");
        System.setProperty("collabhub.home", home.toString());

        AppContext ctx = new AppContext();
        check(ctx.db.users().size() >= 6, "seed users installed");
        check(ctx.db.projects().size() >= 7, "seed projects installed");

        // --- auth ---
        User demo = ctx.auth.login(SeedData.DEMO_EMAIL, SeedData.DEMO_PASSWORD);
        check(demo != null && demo.getName().equals("Ayesha Rahman"), "demo login works");
        boolean threw = false;
        try { ctx.auth.login(SeedData.DEMO_EMAIL, "wrong"); } catch (IllegalArgumentException e) { threw = true; }
        check(threw, "wrong password rejected");

        User newbie = ctx.auth.register("Test Student", "test@uni.edu", "secret1", "secret1",
                "Test University", "CSE", "2nd year",
                Arrays.asList("Python", "GIS"), Arrays.asList("Research"));
        check(newbie != null && ctx.auth.currentUser() == newbie, "registration + auto login");
        threw = false;
        try {
            ctx.auth.register("Dup", "test@uni.edu", "secret1", "secret1", "U", "", "", Arrays.asList(), Arrays.asList());
        } catch (IllegalArgumentException e) { threw = true; }
        check(threw, "duplicate email rejected");

        // --- publish & search ---
        Project mine = ctx.projects.publish(newbie, "Smart Irrigation Research Platform", "IoT & Hardware",
                "A soil-moisture driven irrigation controller with a research dashboard for crop experiments.",
                "Prototype + field trial", "2 hrs/week", Arrays.asList("Python", "IoT"),
                Arrays.asList("Firmware Dev", "Data Analyst"), 4);
        check(ctx.db.project(mine.getId()) != null, "project published");
        check(ctx.projects.discover(demo, "irrigation", "All categories", false, false).size() == 1,
                "search by keyword finds project");
        check(ctx.projects.discover(demo, "", "IoT & Hardware", false, false).size() >= 2,
                "category filter works");
        check(ctx.projects.matchCount(ctx.db.project("p-dengue"), demo) >= 2,
                "skill matching counts overlap (Python + ML on dengue project)");
        check(ctx.projects.matchPercent(ctx.db.project("p-dengue"), demo) > 0,
                "match percent computed");

        // --- apply & accept ---
        Project air = ctx.db.project("p-airquality");
        Application app = ctx.applications.apply(newbie, air, "Data Analyst",
                "I have GIS and Python experience and can help with the sensor data pipeline.");
        check(app.getStatus() == Application.Status.PENDING, "application created pending");
        check(ctx.applications.hasPending(newbie.getId(), air.getId()), "pending detected");
        threw = false;
        try { ctx.applications.apply(newbie, air, "", "duplicate attempt here"); }
        catch (IllegalArgumentException e) { threw = true; }
        check(threw, "duplicate application rejected");
        User tanvir = ctx.db.user("u-tanvir");
        ctx.applications.accept(tanvir, app);
        check(app.getStatus() == Application.Status.ACCEPTED, "application accepted");
        check(air.getMemberIds().contains(newbie.getId()), "applicant added to team");
        boolean teamChatExists = ctx.db.conversations().stream()
                .anyMatch(c -> c.getType() == Conversation.Type.TEAM && air.getId().equals(c.getProjectId()));
        check(teamChatExists, "team chat auto-created");

        // --- chat ---
        Conversation dm = ctx.chat.directWith(newbie, tanvir);
        ctx.chat.send(newbie, dm, "Hello from the smoke test!");
        check(ctx.db.messages(dm.getId()).stream().anyMatch(m -> m.getText().contains("smoke test")),
                "message stored");
        check(ctx.chat.unreadCount(dm, tanvir) >= 1, "unread counted for recipient");
        dm.markRead(tanvir.getId());
        check(ctx.chat.unreadCount(dm, tanvir) == 0, "mark read clears unread");

        // --- profile & password ---
        ctx.auth.updateProfile("Test Student Jr", "Test University", "EEE", "3rd year",
                "Updated bio", Arrays.asList("C++"), Arrays.asList("Robotics"), Arrays.asList("Dean's list"));
        check(newbie.getName().equals("Test Student Jr"), "profile updated");
        ctx.auth.changePassword("secret1", "secret2", "secret2");
        ctx.auth.logout();
        check(ctx.auth.login("test@uni.edu", "secret2") != null, "login with new password");

        // --- persistence round-trip ---
        ctx.db.save();
        DataStore reloaded = new DataStore(home);
        check(reloaded.users().size() == ctx.db.users().size(), "users persisted");
        check(reloaded.projects().size() == ctx.db.projects().size(), "projects persisted");
        check(reloaded.project(air.getId()).getMemberIds().contains(newbie.getId()), "team membership persisted");
        check(reloaded.messages(dm.getId()).size() == ctx.db.messages(dm.getId()).size(), "messages persisted");

        // --- delete project cleanup ---
        ctx.projects.delete(mine);
        check(ctx.db.project(mine.getId()) == null, "project deleted");

        System.out.println("\nALL " + passed + " CHECKS PASSED");
    }
}
