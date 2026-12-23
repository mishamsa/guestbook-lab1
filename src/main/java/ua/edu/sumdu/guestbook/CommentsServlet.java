package ua.edu.sumdu.guestbook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** GET /comments повертає список відгуків, POST /comments додає новий. */
@WebServlet("/comments")
public class CommentsServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private CommentDao dao;

    @Override
    public void init() {
        dao = (CommentDao) getServletContext().getAttribute(AppInit.DAO_ATTRIBUTE);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Comment> comments;
        try {
            comments = dao.findAll();
        } catch (SQLException e) {
            log.error("Cannot read comments", e);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, Map.of("error", "database error"));
            return;
        }
        writeJson(resp, HttpServletResponse.SC_OK, comments);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Кодування треба задати до першого читання параметрів
        req.setCharacterEncoding("UTF-8");
        String author = trim(req.getParameter("author"));
        String text = trim(req.getParameter("text"));

        String error = CommentValidator.validate(author, text);
        if (error != null) {
            log.warn("Comment rejected: {}", error);
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("error", error));
            return;
        }

        try {
            long id = dao.insert(author, text);
            log.info("New comment: id={}, author={}, length={}", id, oneLine(author), text.length());
        } catch (SQLException e) {
            log.error("Cannot save comment", e);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, Map.of("error", "database error"));
            return;
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), body);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    /** Прибирає переноси рядків, щоб автор не міг підробити запис у лозі. */
    private static String oneLine(String value) {
        return value.replaceAll("[\\r\\n]+", " ");
    }
}
