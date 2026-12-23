package ua.edu.sumdu.guestbook;

/** Перевірка даних форми. Повертає текст помилки або null, якщо все гаразд. */
public final class CommentValidator {

    public static final int MAX_AUTHOR = 64;
    public static final int MAX_TEXT = 1000;

    private CommentValidator() {
    }

    public static String validate(String author, String text) {
        if (author == null || author.isBlank()) {
            return "author is required";
        }
        if (author.length() > MAX_AUTHOR) {
            return "author must be at most " + MAX_AUTHOR + " characters";
        }
        if (text == null || text.isBlank()) {
            return "text is required";
        }
        if (text.length() > MAX_TEXT) {
            return "text must be at most " + MAX_TEXT + " characters";
        }
        return null;
    }
}
