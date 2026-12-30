package edu.itc.library.service;

import edu.itc.library.domain.NotificationChannel;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.Member;

/** Use case: notifying members. Depends on domain ports only. */
public class NotificationService {
    private final NotificationChannel channel;

    public NotificationService(NotificationChannel channel) {
        this.channel = channel;
    }

    public void notifyOverdue(Member member, Loan loan) {
        channel.send(member, "Your copy " + loan.copy().barcode() + " was due on " + loan.dueOn() + ".");
    }
}