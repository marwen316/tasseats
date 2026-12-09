package com.tasseats;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AdminProductControllerTest {
 @Test void missingProductCannotBeArchived(){assertThrows(ResponseStatusException.class,()->new AdminProductController(mock(JdbcTemplate.class)).archive(99));}
 @Test void archiveDoesNotDelete(){JdbcTemplate jdbc=mock(JdbcTemplate.class);when(jdbc.update("UPDATE product SET active=false WHERE id=?",1L)).thenReturn(1);new AdminProductController(jdbc).archive(1);verify(jdbc).update("UPDATE product SET active=false WHERE id=?",1L);}
}