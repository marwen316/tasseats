package com.tasseats;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class OrderServiceTest {
 @Test void rejectsEmptyCart(){assertThrows(ResponseStatusException.class,()->new OrderService(mock(JdbcTemplate.class)).quote(List.of()));}
 @Test void usesServerPriceAndCombinesQuantities(){JdbcTemplate jdbc=mock(JdbcTemplate.class);when(jdbc.queryForList("SELECT price_cents,stock FROM product WHERE id=? AND active=true",1L)).thenReturn(List.of(Map.of("price_cents",650,"stock",10)));assertEquals(1950,new OrderService(jdbc).quote(List.of(new OrderService.Line(1,1),new OrderService.Line(1,2))).totalCents());}
 @Test void rejectsInsufficientStock(){JdbcTemplate jdbc=mock(JdbcTemplate.class);when(jdbc.queryForList("SELECT price_cents,stock FROM product WHERE id=? AND active=true",1L)).thenReturn(List.of(Map.of("price_cents",650,"stock",1)));assertThrows(ResponseStatusException.class,()->new OrderService(jdbc).quote(List.of(new OrderService.Line(1,2))));}
}