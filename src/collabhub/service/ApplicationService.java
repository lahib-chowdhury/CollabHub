package collabhub.service;

import collabhub.data.DataStore;
import collabhub.model.Application;
import collabhub.model.Project;
import collabhub.model.User;

import java.util.ArrayList;
import java.util.List;

/** Applying to projects and reviewing applications (accept / reject). */
public class ApplicationService {
    private final DataStore db;
    private final ChatService chat;

    public ApplicationService(DataStore db, ChatService chat) {
        this.db = db;
        this.chat = chat;
    }

    public Application apply(User applicant, Project p, String role, String message) {
        if (p.getOwnerId().equals(applicant.getId()))
            throw new IllegalArgumentException("You own this project — you're already on the team!");
        if (p.getMemberIds().contains(applicant.getId()))
            throw new IllegalArgumentException("You are already a member of this project.");
        if (p.getStatus() != Project.Status.OPEN)
            throw new IllegalArgumentException("This project is not open for new collaborators.");
        if (p.isFull())
            throw new IllegalArgumentException("This team is already full.");
        if (hasPending(applicant.getId(), p.getId()))
            throw new IllegalArgumentException("You already have a pending application for this project.");
        if (message == null || message.trim().length() < 10)
            throw new IllegalArgumentException("Please write a short note (at least 10 characters) about how you can contribute.");

        Application a = new Application(db.newId("a"), p.getId(), applicant.getId(), role, message.trim());
        db.addApplication(a);

        // Open a direct conversation with the owner and drop the pitch there too.
        User owner = db.user(p.getOwnerId());
        if (owner != null) {
            chat.sendDirect(applicant, owner,
                    "Hi " + owner.getName().split(" ")[0] + "! I applied to join \"" + p.getTitle() + "\""
                            + (role == null || role.isEmpty() ? "" : " as " + role) + ".\n\n" + message.trim());
        }
        db.save();
        return a;
    }

    public boolean hasPending(String userId, String projectId) {
        return db.applicationsForProject(projectId).stream()
                .anyMatch(a -> a.getApplicantId().equals(userId) && a.getStatus() == Application.Status.PENDING);
    }

    public Application findActive(String userId, String projectId) {
        return db.applicationsForProject(projectId).stream()
                .filter(a -> a.getApplicantId().equals(userId)
                        && (a.getStatus() == Application.Status.PENDING || a.getStatus() == Application.Status.ACCEPTED))
                .findFirst().orElse(null);
    }

    public void accept(User owner, Application a) {
        Project p = db.project(a.getProjectId());
        requireOwner(owner, p);
        if (a.getStatus() != Application.Status.PENDING)
            throw new IllegalArgumentException("This application was already decided.");
        if (p.isFull())
            throw new IllegalArgumentException("The team is full — increase the team size first.");
        a.setStatus(Application.Status.ACCEPTED);
        a.setDecidedAt(System.currentTimeMillis());
        if (!p.getMemberIds().contains(a.getApplicantId())) p.getMemberIds().add(a.getApplicantId());

        User applicant = db.user(a.getApplicantId());
        if (applicant != null) {
            chat.sendDirect(owner, applicant,
                    "Great news — your application to \"" + p.getTitle() + "\" has been accepted! "
                            + "Welcome to the team. Join the team chat to get started.");
            chat.teamChatFor(p); // ensure team chat exists
            chat.sendSystemToTeam(p, applicant.getName() + " joined the team as " + a.getRole() + ". Say hi!");
        }
        db.save();
    }

    public void reject(User owner, Application a) {
        Project p = db.project(a.getProjectId());
        requireOwner(owner, p);
        if (a.getStatus() != Application.Status.PENDING)
            throw new IllegalArgumentException("This application was already decided.");
        a.setStatus(Application.Status.REJECTED);
        a.setDecidedAt(System.currentTimeMillis());
        User applicant = db.user(a.getApplicantId());
        if (applicant != null) {
            chat.sendDirect(owner, applicant,
                    "Thanks for applying to \"" + p.getTitle() + "\". After review we won't be moving forward "
                            + "this time, but I hope we can collaborate on a future project!");
        }
        db.save();
    }

    public void withdraw(User applicant, Application a) {
        if (!a.getApplicantId().equals(applicant.getId()))
            throw new IllegalArgumentException("This is not your application.");
        if (a.getStatus() != Application.Status.PENDING)
            throw new IllegalArgumentException("Only pending applications can be withdrawn.");
        a.setStatus(Application.Status.WITHDRAWN);
        a.setDecidedAt(System.currentTimeMillis());
        db.save();
    }

    /** Applications received across all projects owned by the user. */
    public List<Application> receivedBy(String ownerId) {
        List<Application> out = new ArrayList<>();
        for (Application a : db.applications()) {
            Project p = db.project(a.getProjectId());
            if (p != null && p.getOwnerId().equals(ownerId)) out.add(a);
        }
        out.sort((x, y) -> {
            int px = x.getStatus() == Application.Status.PENDING ? 0 : 1;
            int py = y.getStatus() == Application.Status.PENDING ? 0 : 1;
            if (px != py) return px - py;
            return Long.compare(y.getCreatedAt(), x.getCreatedAt());
        });
        return out;
    }

    public long pendingReceivedCount(String ownerId) {
        return receivedBy(ownerId).stream().filter(a -> a.getStatus() == Application.Status.PENDING).count();
    }

    private void requireOwner(User u, Project p) {
        if (p == null) throw new IllegalArgumentException("Project no longer exists.");
        if (!p.getOwnerId().equals(u.getId()))
            throw new IllegalArgumentException("Only the project owner can review applications.");
    }
}
