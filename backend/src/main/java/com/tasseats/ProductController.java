package com.tasseats;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
class ProductController {
 private final JdbcTemplate jdbc;
 ProductController(JdbcTemplate jdbc) { this.jdbc = jdbc; }
 record Product(long id, String nameFr, String nameEn, int priceCents) {}
 @GetMapping List<Product> products() {
  return jdbc.query("SELECT id,name_fr,name_en,price_cents FROM product WHERE active = true ORDER BY id", (rs,n) -> new Product(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getInt(4)));
 }
}