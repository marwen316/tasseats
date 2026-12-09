package com.tasseats;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/admin/products")
class AdminProductController {
 private final JdbcTemplate jdbc;
 AdminProductController(JdbcTemplate jdbc){this.jdbc=jdbc;}
 record Input(@NotBlank @Size(max=200) String nameFr,@NotBlank @Size(max=200) String nameEn,@NotNull @PositiveOrZero Integer priceCents,@NotNull @PositiveOrZero Integer stock,@NotNull Boolean active,@NotNull @Size(max=10000) String descriptionFr,@NotNull @Size(max=10000) String descriptionEn,@Size(max=2000) String imageUrl,@Size(max=2000) String videoUrl){}
 @GetMapping List<Map<String,Object>> list(){return jdbc.queryForList("SELECT * FROM product ORDER BY id");}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Map<String,Long> create(@Valid @RequestBody Input p){
 Long id=jdbc.queryForObject("INSERT INTO product(name_fr,name_en,price_cents,stock,active,description_fr,description_en,image_url,video_url) VALUES (?,?,?,?,?,?,?,?,?) RETURNING id",Long.class,p.nameFr(),p.nameEn(),p.priceCents(),p.stock(),p.active(),p.descriptionFr(),p.descriptionEn(),p.imageUrl(),p.videoUrl());return Map.of("id",id);}
 @PutMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void update(@PathVariable long id,@Valid @RequestBody Input p){
 if(jdbc.update("UPDATE product SET name_fr=?,name_en=?,price_cents=?,stock=?,active=?,description_fr=?,description_en=?,image_url=?,video_url=? WHERE id=?",p.nameFr(),p.nameEn(),p.priceCents(),p.stock(),p.active(),p.descriptionFr(),p.descriptionEn(),p.imageUrl(),p.videoUrl(),id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void archive(@PathVariable long id){if(jdbc.update("UPDATE product SET active=false WHERE id=?",id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
}