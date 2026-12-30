package edu.itc.library.infrastructure;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.NotificationChannel;

/** Infrastructure adapter: realises the {@link NotificationChannel} port via email. */
public class EmailChannel implements NotificationChannel {
    @Override
    public void send(Member member, String message) {
        System.out.println("[EMAIL] to " + member.name() + " <" + member.email().email() + ">: " + message);
    }
}