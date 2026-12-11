package collabhub.data;

import collabhub.model.*;
import collabhub.util.Passwords;

import java.util.Arrays;
import java.util.List;

/**
 * Demo content installed on first launch so CollabHub feels alive.
 * Every demo account uses the password: demo123
 */
public final class SeedData {
    public static final String DEMO_EMAIL = "ayesha@collabhub.dev";
    public static final String DEMO_PASSWORD = "demo123";

    private static final long HOUR = 3_600_000L;
    private static final long DAY = 24 * HOUR;

    private SeedData() {}

    public static void install(DataStore db) {
        long now = System.currentTimeMillis();

        User ayesha = user(db, "u-ayesha", "Ayesha Rahman", DEMO_EMAIL,
                "University of Dhaka", "Computer Science & Engineering", "3rd year",
                "AI enthusiast who loves turning research ideas into working prototypes. Looking for teammates for NLP and health-tech projects.",
                list("Python", "Machine Learning", "Data Analysis", "Pandas", "Research Writing"),
                list("Artificial Intelligence", "Natural Language Processing", "Health Tech"),
                list("Champion — Inter-University Datathon 2024", "Published a paper on Bangla text classification"));
        User tanvir = user(db, "u-tanvir", "Tanvir Ahmed", "tanvir@collabhub.dev",
                "BUET", "Electrical & Electronic Engineering", "4th year",
                "Embedded systems tinkerer. I build sensors, robots and the firmware that drives them.",
                list("C++", "Arduino", "IoT", "PCB Design", "Embedded Systems"),
                list("IoT & Hardware", "Robotics", "Automation"),
                list("Finalist — Robo Soccer Championship 2023"));
        User nusrat = user(db, "u-nusrat", "Nusrat Jahan", "nusrat@collabhub.dev",
                "North South University", "Business Administration", "2nd year",
                "Aspiring product manager. I enjoy shaping ideas into products people actually want to use.",
                list("Market Research", "Product Design", "Figma", "Public Speaking"),
                list("Entrepreneurship", "Product Management", "EdTech"),
                list("Runner-up — HULT Prize campus round"));
        User sadia = user(db, "u-sadia", "Sadia Islam", "sadia@collabhub.dev",
                "BRAC University", "Computer Science", "3rd year",
                "Full-stack developer. React on the front, Java on the back.",
                list("Java", "React", "SQL", "UI/UX Design", "JavaScript"),
                list("Web Development", "EdTech", "Open Source"),
                list("Built a campus marketplace used by 500+ students"));
        User rafid = user(db, "u-rafid", "Rafid Hasan", "rafid@collabhub.dev",
                "University of Dhaka", "Statistics", "Masters 1st year",
                "Statistician in training. I like rigorous experiments and honest data.",
                list("R", "Statistics", "Data Visualization", "Python", "Survey Design"),
                list("Data Science", "Research", "Public Health"),
                list("Research assistant — public health survey lab"));
        User mim = user(db, "u-mim", "Farhana Mim", "mim@collabhub.dev",
                "Jahangirnagar University", "Environmental Science", "4th year",
                "Environmental researcher focused on air quality and climate resilience in Dhaka.",
                list("GIS", "Field Research", "Data Analysis", "Technical Writing"),
                list("Climate Tech", "Research", "Sustainability"),
                list("Led a campus air-quality monitoring drive"));

        // ---------- Projects ----------
        Project p1 = project(db, "p-banglanlp", ayesha, "Bangla Sentiment Analysis for Product Reviews",
                "Artificial Intelligence",
                "A research project building a sentiment analysis model for Bangla e-commerce reviews. We have collected 12,000 annotated reviews and a baseline model; now we want to push accuracy with transformer architectures and ship a small demo app.",
                "1) Build a clean Bangla review corpus\n2) Fine-tune a transformer classifier\n3) Publish results and an open demo",
                "Around 5 hours per week, weekly online sync on Fridays. Open to students from any university.",
                list("Python", "Machine Learning", "Natural Language Processing", "Data Analysis"),
                list("ML Engineer", "Data Annotator", "Frontend Developer"),
                5, now - 6 * DAY);
        p1.getMemberIds().add(rafid.getId());
        p1.setStatus(Project.Status.IN_PROGRESS);

        Project p2 = project(db, "p-campushub", sadia, "CampusHub — Student Marketplace Web App",
                "Web Development",
                "A marketplace where students of a campus can buy, sell and exchange books, notes and gadgets safely. The MVP has listings and chat; we need help with payments, search and a recommendation feed.",
                "Launch on two campuses this semester with 300+ active listings.",
                "Comfortable with Git and code reviews. 4-6 hours per week.",
                list("React", "Java", "SQL", "UI/UX Design"),
                list("Backend Developer", "UI/UX Designer", "QA Tester"),
                5, now - 4 * DAY);
        p2.getMemberIds().add(nusrat.getId());

        Project p3 = project(db, "p-airquality", tanvir, "Low-Cost Air Quality Sensor Network for Dhaka",
                "IoT & Hardware",
                "Building 15 solar-powered sensor nodes (PM2.5, CO2, humidity) placed around Dhaka, streaming to a live public dashboard. Hardware v1 works; we need help with the dashboard, calibration and data analysis.",
                "Deploy 15 calibrated nodes and publish an open air-quality dataset.",
                "Hardware folks should be able to meet in Dhaka once a week; software folks can work remotely.",
                list("IoT", "Arduino", "Data Visualization", "JavaScript", "GIS"),
                list("Dashboard Developer", "Data Analyst", "Field Deployment Lead"),
                6, now - 9 * DAY);
        p3.getMemberIds().add(mim.getId());

        Project p4 = project(db, "p-studybuddy", nusrat, "StudyBuddy — Peer Tutoring Matchmaking",
                "Entrepreneurship",
                "A platform that matches students who need help in a course with seniors who aced it. We validated demand with a 200-response survey and now want a pilot app plus a go-to-market plan for one campus.",
                "Run a 2-month pilot with 50 tutoring matches and measure satisfaction.",
                "Business and tech students both welcome. 3-5 hours per week.",
                list("Market Research", "Mobile Development", "Figma", "Product Design"),
                list("Mobile Developer", "Growth Marketer", "Product Designer"),
                4, now - 2 * DAY);

        Project p5 = project(db, "p-dengue", rafid, "Early Dengue Outbreak Prediction from Clinic Data",
                "Data Science",
                "Research collaboration with a local clinic to model dengue case counts from anonymized records and weather data. Goal is a simple early-warning model the clinic can actually use.",
                "Fit and validate a forecasting model; write up results for a student research journal.",
                "Statistics or ML background preferred. Data is anonymized; ethics training provided.",
                list("Statistics", "Python", "R", "Machine Learning", "Data Visualization"),
                list("ML Researcher", "Data Engineer"),
                4, now - 12 * DAY);
        p5.setStatus(Project.Status.IN_PROGRESS);
        p5.getMemberIds().add(ayesha.getId());

        Project p6 = project(db, "p-greenroute", mim, "GreenRoute — Cycling Safety Map",
                "Research",
                "Mapping the safest cycling routes across Dhaka using crowd-sourced reports and field audits, then publishing an interactive map and a policy brief for city planners.",
                "Audit 40 km of roads and publish the map + brief.",
                "Field volunteers in Dhaka and one web developer for the map.",
                list("GIS", "Field Research", "JavaScript", "Technical Writing"),
                list("Web Mapper", "Field Auditor", "Policy Writer"),
                5, now - 1 * DAY);

        Project p7 = project(db, "p-braille", ayesha, "Bangla Text-to-Braille Converter",
                "Research",
                "An accessibility tool converting Bangla digital text to Grade-1 Braille output for refreshable displays, built with a visually-impaired student association.",
                "Prototype converter + usability study with 10 participants.",
                "Empathy and patience matter more than experience. 4 hours per week.",
                list("Python", "Accessibility", "Embedded Systems", "User Research"),
                list("Embedded Developer", "UX Researcher"),
                4, now - 15 * DAY);
        p7.setStatus(Project.Status.COMPLETED);
        p7.getMemberIds().add(tanvir.getId());

        // ---------- Applications ----------
        Application a1 = new Application("a-1", p1.getId(), sadia.getId(), "Frontend Developer",
                "I can build the demo interface in React and I have experience deploying Java backends. Excited about Bangla NLP!");
        db.addApplication(a1);
        Application a2 = new Application("a-2", p1.getId(), tanvir.getId(), "ML Engineer",
                "Strong C++/Python background; I want to move into ML engineering and this looks like a great research team.");
        db.addApplication(a2);
        Application a3 = new Application("a-3", p3.getId(), sadia.getId(), "Dashboard Developer",
                "I build dashboards with React — happy to own the live map and charts.");
        db.addApplication(a3);
        Application a4 = new Application("a-4", p4.getId(), ayesha.getId(), "Any role",
                "I can help with the matching algorithm and any ML-flavoured ranking of tutors.");
        a4.setStatus(Application.Status.PENDING);
        db.addApplication(a4);
        Application a5 = new Application("a-5", p2.getId(), ayesha.getId(), "Backend Developer",
                "Would love to help add recommendations to the feed.");
        a5.setStatus(Application.Status.REJECTED);
        a5.setDecidedAt(now - 2 * DAY);
        db.addApplication(a5);

        // ---------- Conversations & messages ----------
        Conversation team1 = new Conversation("c-team-banglanlp", Conversation.Type.TEAM);
        team1.setProjectId(p1.getId());
        db.addConversation(team1);
        message(db, team1, ayesha, "Welcome aboard Rafid! I pushed the cleaned corpus to our shared folder.", now - 5 * DAY);
        message(db, team1, rafid, "Thanks! I ran baseline stats — class imbalance is real: 68% positive reviews.", now - 5 * DAY + 2 * HOUR);
        message(db, team1, ayesha, "Good catch. Let's try weighted loss first, then augmentation.", now - 4 * DAY);
        message(db, team1, rafid, "Agreed. I'll prepare the evaluation protocol by Friday's sync.", now - 3 * HOUR);

        Conversation dm1 = new Conversation("c-dm-ayesha-sadia", Conversation.Type.DIRECT);
        dm1.getParticipants().addAll(Arrays.asList(ayesha.getId(), sadia.getId()));
        db.addConversation(dm1);
        message(db, dm1, sadia, "Hi Ayesha! I applied to your Bangla NLP project as frontend dev.", now - 2 * DAY);
        message(db, dm1, ayesha, "Hi Sadia! Saw your application — your marketplace project looks great. Reviewing this week!", now - 2 * DAY + HOUR);
        message(db, dm1, sadia, "Amazing, thank you! Happy to share a Figma mock of the demo page.", now - 1 * DAY);

        Conversation dm2 = new Conversation("c-dm-ayesha-tanvir", Conversation.Type.DIRECT);
        dm2.getParticipants().addAll(Arrays.asList(ayesha.getId(), tanvir.getId()));
        db.addConversation(dm2);
        message(db, dm2, tanvir, "Great work on the Braille converter. Are you joining any hardware projects this term?", now - 8 * DAY);
        message(db, dm2, ayesha, "Thanks Tanvir! Your air-quality network sounds fascinating — let's talk about the data side.", now - 8 * DAY + 3 * HOUR);

        Conversation team5 = new Conversation("c-team-dengue", Conversation.Type.TEAM);
        team5.setProjectId(p5.getId());
        db.addConversation(team5);
        message(db, team5, rafid, "Clinic approved our data-sharing agreement! Anonymized extracts arrive Monday.", now - 6 * DAY);
        message(db, team5, ayesha, "Fantastic. I'll set up the modelling repo this weekend.", now - 6 * DAY + 5 * HOUR);
        message(db, team5, rafid, "Perfect. Weather data is already merged for 2019-2024.", now - 20 * HOUR);
    }

    private static User user(DataStore db, String id, String name, String email, String uni,
                             String dept, String year, String bio,
                             List<String> skills, List<String> interests, List<String> achievements) {
        String salt = Passwords.newSalt();
        User u = new User(id, name, email, Passwords.hash(DEMO_PASSWORD, salt), salt);
        u.setUniversity(uni);
        u.setDepartment(dept);
        u.setYear(year);
        u.setBio(bio);
        u.setSkills(skills);
        u.setInterests(interests);
        u.setAchievements(achievements);
        db.addUser(u);
        return u;
    }

    private static Project project(DataStore db, String id, User owner, String title, String category,
                                   String desc, String objectives, String requirements,
                                   List<String> skills, List<String> roles, int teamSize, long createdAt) {
        Project p = new Project(id, owner.getId(), title);
        p.setCategory(category);
        p.setDescription(desc);
        p.setObjectives(objectives);
        p.setRequirements(requirements);
        p.setRequiredSkills(skills);
        p.setRoles(roles);
        p.setTeamSize(teamSize);
        p.setCreatedAt(createdAt);
        db.addProject(p);
        return p;
    }

    private static void message(DataStore db, Conversation c, User sender, String text, long when) {
        Message m = new Message(db.newId("m"), c.getId(), sender.getId(), text);
        m.setSentAt(when);
        db.addMessage(m);
    }

    private static List<String> list(String... items) {
        return new java.util.ArrayList<>(Arrays.asList(items));
    }
}
