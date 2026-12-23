package ua.edu.sumdu.guestbook;

import java.time.Instant;

/** Один відгук у книзі. */
public record Comment(long id, String author, String text, Instant createdAt) {
}
