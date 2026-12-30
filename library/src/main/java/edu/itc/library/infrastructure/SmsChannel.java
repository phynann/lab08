package edu.itc.library.infrastructure;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.NotificationChannel;

/** Infrastructure adapter: realises the {@link NotificationChannel} port via SMS. */
public class SmsChannel implements NotificationChannel {
    @Override
    public void send(Member member, String message) {
        System.out.println("[SMS] to " + member.name() + ": " + message);
    }
}