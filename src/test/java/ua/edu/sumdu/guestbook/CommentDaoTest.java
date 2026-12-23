package ua.edu.sumdu.guestbook;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentDaoTest {

    @Test
    void returnsNewestCommentFirst() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        CommentDao dao = new CommentDao(dataSource);
        dao.createSchema();

        long first = dao.insert("Олена", "Перший відгук");
        long second = dao.insert("Іван", "Другий відгук");

        List<Comment> comments = dao.findAll();
        assertTrue(second > first);
        assertEquals(List.of("Іван", "Олена"), comments.stream().map(Comment::author).toList());
        assertEquals("Другий відгук", comments.get(0).text());
    }
}
