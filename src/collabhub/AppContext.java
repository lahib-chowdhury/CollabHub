package collabhub;

import collabhub.data.DataStore;
import collabhub.model.User;
import collabhub.service.ApplicationService;
import collabhub.service.AuthService;
import collabhub.service.ChatService;
import collabhub.service.ProjectService;

/** Wires the data store and services together; shared by all windows. */
public class AppContext {
    public final DataStore db;
    public final AuthService auth;
    public final ProjectService projects;
    public final ApplicationService applications;
    public final ChatService chat;

    public AppContext() {
        db = new DataStore(DataStore.defaultHome());
        auth = new AuthService(db);
        chat = new ChatService(db);
        projects = new ProjectService(db);
        applications = new ApplicationService(db, chat);
    }

    public User me() { return auth.currentUser(); }
}
