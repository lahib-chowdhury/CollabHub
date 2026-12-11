package collabhub.ui.pages;

import collabhub.AppContext;
import collabhub.model.Conversation;
import collabhub.model.Message;
import collabhub.model.Project;
import collabhub.model.User;
import collabhub.ui.*;
import collabhub.util.Times;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

/** Direct messages and project team chats. */
public class MessagesPage extends JPanel implements Page {
    private final AppContext ctx;
    private final MainFrame frame;

    private final JPanel convList = Ui.stack(6);
    private final JPanel chatArea = new JPanel(new BorderLayout());
    private final JPanel bubbleStack = Ui.stack(10);
    private final JTextArea composer = Ui.area(2, "Write a message…  (Enter to send, Shift+Enter for a new line)");
    private final Ui.FlatButton sendBtn = Ui.iconButton("Send", "send", Ui.ButtonKind.PRIMARY);

    private String selectedId;
    private int lastRenderedCount = -1;
    private JScrollPane bubbleScroll;
    private final Timer poller;

    public MessagesPage(AppContext ctx, MainFrame frame) {
        this.ctx = ctx;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = Ui.transparent();
        header.setLayout(new BorderLayout());
        JPanel titles = Ui.transparent();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.h1("Messages"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.muted("Talk to project owners, applicants and your teams."));
        header.add(titles, BorderLayout.WEST);
        Ui.FlatButton newChat = Ui.iconButton("New message", "plus", Ui.ButtonKind.PRIMARY);
        newChat.addActionListener(e -> {
            NewChatDialog d = new NewChatDialog(frame, ctx);
            d.setVisible(true);
            if (d.selectedUser != null) frame.openChatWith(d.selectedUser);
        });
        JPanel wrap = Ui.transparent();
        wrap.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        wrap.add(newChat);
        header.add(wrap, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ----- left: conversations -----
        Ui.RoundedPanel left = Ui.card();
        left.setLayout(new BorderLayout());
        left.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        left.setPreferredSize(new Dimension(300, 0));
        JScrollPane convScroll = Ui.scroll(convList);
        convScroll.getViewport().setBackground(Theme.CARD);
        left.add(convScroll, BorderLayout.CENTER);

        // ----- right: chat -----
        Ui.RoundedPanel right = Ui.card();
        right.setLayout(new BorderLayout());
        right.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        chatArea.setOpaque(false);
        right.add(chatArea, BorderLayout.CENTER);

        JPanel split = Ui.transparent();
        split.setLayout(new BorderLayout(14, 0));
        split.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        split.add(left, BorderLayout.WEST);
        split.add(right, BorderLayout.CENTER);
        add(split, BorderLayout.CENTER);

        // composer key bindings
        composer.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "send");
        composer.getActionMap().put("send", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { sendCurrent(); }
        });
        sendBtn.addActionListener(e -> sendCurrent());

        poller = new Timer(2000, e -> {
            if (!isShowing()) return;
            if (selectedId != null) {
                Conversation c = ctx.db.conversation(selectedId);
                if (c != null) {
                    int count = ctx.db.messages(selectedId).size();
                    if (count != lastRenderedCount) renderChat(c);
                }
            }
        });
        poller.start();
    }

    public void selectConversation(String id) {
        selectedId = id;
        Conversation c = ctx.db.conversation(id);
        if (c != null) {
            c.markRead(ctx.me().getId());
            ctx.db.save();
        }
        buildConvList();
        if (c != null) renderChat(c);
    }

    @Override
    public void refresh() {
        Conversation c = selectedId == null ? null : ctx.db.conversation(selectedId);
        if (c == null || !ctx.chat.canAccess(ctx.me(), c)) {
            List<Conversation> all = ctx.chat.conversationsFor(ctx.me(), null);
            c = all.isEmpty() ? null : all.get(0);
            selectedId = c == null ? null : c.getId();
        }
        if (c != null) {
            c.markRead(ctx.me().getId());
            ctx.db.save();
        }
        buildConvList();
        if (c != null) {
            renderChat(c);
        } else {
            lastRenderedCount = -1;
            chatArea.removeAll();
            chatArea.add(Ui.emptyState("chat", "No conversations yet",
                    "Message a project owner or start a new chat."), BorderLayout.CENTER);
            chatArea.revalidate();
            chatArea.repaint();
        }
    }

    private void buildConvList() {
        convList.removeAll();
        List<Conversation> all = ctx.chat.conversationsFor(ctx.me(), null);
        for (Conversation c : all) {
            convList.add(convItem(c));
        }
        if (all.isEmpty()) {
            convList.add(Ui.emptyState("chat", "No chats", "Start one with New message."));
        }
        convList.revalidate();
        convList.repaint();
    }

    private JComponent convItem(Conversation c) {
        boolean selected = c.getId().equals(selectedId);
        Ui.RoundedPanel item = new Ui.RoundedPanel(12,
                selected ? Theme.PRIMARY_SOFT : Theme.CARD, null);
        item.setLayout(new BorderLayout(10, 0));
        item.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        User me = ctx.me();
        if (c.getType() == Conversation.Type.TEAM) {
            JLabel teamIcon = new JLabel(new VectorIcon("users", 22, Theme.PRIMARY));
            teamIcon.setPreferredSize(new Dimension(36, 36));
            teamIcon.setHorizontalAlignment(SwingConstants.CENTER);
            item.add(teamIcon, BorderLayout.WEST);
        } else {
            User other = ctx.chat.otherParticipant(c, me);
            item.add(other == null ? Ui.label("?", Theme.BODY, Theme.MUTED) : Ui.avatar(other, 36), BorderLayout.WEST);
        }

        JPanel text = Ui.transparent();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        String title = ctx.chat.title(c, me);
        if (title.length() > 22) title = title.substring(0, 21) + "…";
        text.add(Ui.label(title, Theme.SMALL_BOLD, Theme.INK));
        Message last = ctx.db.lastMessage(c.getId());
        String preview = last == null ? "No messages yet"
                : (last.getSenderId().equals(me.getId()) ? "You: " : "") + last.getText().replace("\n", " ");
        if (preview.length() > 30) preview = preview.substring(0, 29) + "…";
        text.add(Ui.label(preview, Theme.TINY, Theme.FAINT));
        item.add(text, BorderLayout.CENTER);

        JPanel east = Ui.transparent();
        east.setLayout(new BoxLayout(east, BoxLayout.Y_AXIS));
        if (last != null) east.add(Ui.label(Times.ago(last.getSentAt()).replace(" ago", ""), Theme.TINY, Theme.FAINT));
        long unread = ctx.chat.unreadCount(c, me);
        if (unread > 0) {
            east.add(Box.createVerticalStrut(4));
            east.add(Ui.countBadge(unread));
        }
        item.add(east, BorderLayout.EAST);

        Ui.onClick(item, () -> selectConversation(c.getId()));
        return item;
    }

    private void renderChat(Conversation c) {
        chatArea.removeAll();
        User me = ctx.me();

        // header
        JPanel header = Ui.transparent();
        header.setLayout(new BorderLayout(10, 0));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JPanel left = Ui.transparent();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Ui.label(ctx.chat.title(c, me), Theme.H3, Theme.INK));
        String subtitle;
        if (c.getType() == Conversation.Type.TEAM) {
            Project p = ctx.db.project(c.getProjectId());
            subtitle = p == null ? "Team chat" : "Team chat · " + p.filledPositions() + " members";
        } else {
            User other = ctx.chat.otherParticipant(c, me);
            subtitle = other == null ? "" : other.affiliation();
        }
        left.add(Ui.label(subtitle, Theme.TINY, Theme.FAINT));
        header.add(left, BorderLayout.CENTER);

        JPanel headerActions = Ui.transparent();
        headerActions.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        if (c.getType() == Conversation.Type.TEAM) {
            Project p = ctx.db.project(c.getProjectId());
            if (p != null) {
                Ui.FlatButton view = Ui.outline("View project");
                view.addActionListener(e -> frame.openProject(p));
                headerActions.add(view);
            }
        } else {
            User other = ctx.chat.otherParticipant(c, me);
            if (other != null) {
                Ui.FlatButton profile = Ui.outline("View profile");
                profile.addActionListener(e -> frame.openUserProfile(other));
                headerActions.add(profile);
            }
        }
        header.add(headerActions, BorderLayout.EAST);
        JPanel headerWrap = Ui.transparent();
        headerWrap.setLayout(new BorderLayout());
        headerWrap.add(header, BorderLayout.CENTER);
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.LINE);
        headerWrap.add(sep, BorderLayout.SOUTH);
        chatArea.add(headerWrap, BorderLayout.NORTH);

        // bubbles
        bubbleStack.removeAll();
        bubbleStack.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        List<Message> msgs = ctx.db.messages(c.getId());
        String lastDay = "";
        for (Message m : msgs) {
            String day = Times.day(m.getSentAt());
            if (!day.equals(lastDay)) {
                JPanel dayRow = Ui.transparent();
                dayRow.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
                dayRow.setAlignmentX(Component.LEFT_ALIGNMENT);
                dayRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
                dayRow.add(Ui.chip(day, new Color(0xF1F2F6), Theme.MUTED));
                bubbleStack.add(dayRow);
                bubbleStack.add(Box.createVerticalStrut(8));
                lastDay = day;
            }
            bubbleStack.add(bubbleRow(c, m));
            bubbleStack.add(Box.createVerticalStrut(8));
        }
        if (msgs.isEmpty()) {
            bubbleStack.add(Ui.emptyState("chat", "Say hello", "This is the beginning of your conversation."));
        }
        lastRenderedCount = msgs.size();

        bubbleScroll = Ui.scroll(bubbleStack);
        bubbleScroll.getViewport().setBackground(new Color(0xF8F9FC));
        chatArea.add(bubbleScroll, BorderLayout.CENTER);

        // composer
        JPanel composerPanel = Ui.transparent();
        composerPanel.setLayout(new BorderLayout(10, 0));
        composerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 14, 16));
        composer.setText("");
        JScrollPane composerScroll = new JScrollPane(composer);
        composerScroll.setBorder(new Ui.RoundedBorder(10, Theme.LINE));
        composerScroll.setPreferredSize(new Dimension(300, 56));
        composerScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        composerPanel.add(composerScroll, BorderLayout.CENTER);
        JPanel sendWrap = Ui.transparent();
        sendWrap.setLayout(new BorderLayout());
        sendWrap.add(sendBtn, BorderLayout.SOUTH);
        composerPanel.add(sendWrap, BorderLayout.EAST);
        chatArea.add(composerPanel, BorderLayout.SOUTH);

        c.markRead(me.getId());
        ctx.db.save();

        chatArea.revalidate();
        chatArea.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = bubbleScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private JPanel bubbleRow(Conversation c, Message m) {
        User me = ctx.me();
        boolean mine = m.getSenderId().equals(me.getId());
        User sender = ctx.db.user(m.getSenderId());

        JPanel row = Ui.transparent();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        Ui.RoundedPanel bubble = new Ui.RoundedPanel(14,
                mine ? Theme.PRIMARY : Theme.CARD, mine ? null : Theme.LINE);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        if (!mine && c.getType() == Conversation.Type.TEAM && sender != null) {
            JLabel who = Ui.label(sender.getName(), Theme.TINY.deriveFont(Font.BOLD), Theme.avatarColor(sender.getId()));
            who.setAlignmentX(Component.LEFT_ALIGNMENT);
            bubble.add(who);
            bubble.add(Box.createVerticalStrut(3));
        }
        JLabel text = Ui.wrap(m.getText(), 340, Theme.BODY, mine ? Color.WHITE : Theme.INK);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        bubble.add(text);
        bubble.add(Box.createVerticalStrut(3));
        JLabel time = Ui.label(Times.clock(m.getSentAt()), Theme.TINY,
                mine ? new Color(0xC7CBF5) : Theme.FAINT);
        time.setAlignmentX(Component.LEFT_ALIGNMENT);
        bubble.add(time);

        // keep the bubble at its natural size (no stretching by BoxLayout)
        Dimension nat = bubble.getPreferredSize();
        bubble.setMaximumSize(new Dimension(Math.min(nat.width, 420), nat.height));

        if (mine) {
            row.add(Box.createHorizontalGlue());
            row.add(bubble);
        } else {
            if (sender != null) {
                row.add(Ui.avatar(sender, 26));
                row.add(Box.createHorizontalStrut(8));
            }
            row.add(bubble);
            row.add(Box.createHorizontalGlue());
        }
        // size to content
        row.setPreferredSize(new Dimension(10, bubble.getPreferredSize().height + 4));
        return row;
    }

    private void sendCurrent() {
        if (selectedId == null) return;
        Conversation c = ctx.db.conversation(selectedId);
        if (c == null) return;
        String text = composer.getText().trim();
        if (text.isEmpty()) return;
        ctx.chat.send(ctx.me(), c, text);
        renderChat(c);
        buildConvList();
        composer.requestFocusInWindow();
    }
}
