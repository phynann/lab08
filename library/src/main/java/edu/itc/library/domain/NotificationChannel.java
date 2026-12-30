package edu.itc.library.domain;

/** Port: sending a notice to a member. Implemented by infrastructure adapters. */
public interface NotificationChannel {
    void send(Member member, String message);
}