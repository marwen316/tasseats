package com.tasseats;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class ProductControllerTest {
 @Test void returnsCatalog() {
  JdbcTemplate jdbc = mock(JdbcTemplate.class);
  var product = new ProductController.Product(1L,"Harissa","Harissa",650);
  when(jdbc.query(anyString(), org.mockito.ArgumentMatchers.<RowMapper<ProductController.Product>>any())).thenReturn(List.of(product));
  assertEquals(List.of(product), new ProductController(jdbc).products());
 }
}