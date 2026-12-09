package com.tasseats;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
class ProductController {
 private final JdbcTemplate jdbc;
 ProductController(JdbcTemplate jdbc) { this.jdbc = jdbc; }
 record Product(long id, String nameFr, String nameEn, int priceCents, int stock, String descriptionFr, String descriptionEn, String imageUrl, String videoUrl) { Product(long id,String nameFr,String nameEn,int priceCents){this(id,nameFr,nameEn,priceCents,0,null,null,null,null);} }
 @GetMapping List<Product> products() {
  return jdbc.query("SELECT id,name_fr,name_en,price_cents,stock,description_fr,description_en,image_url,video_url FROM product WHERE active = true ORDER BY id", (rs,n) -> new Product(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getInt(5),rs.getString(6),rs.getString(7),rs.getString(8),rs.getString(9)));
 }
}