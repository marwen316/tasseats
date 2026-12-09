package com.tasseats;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
class OrderService {
 private final JdbcTemplate jdbc;
 OrderService(JdbcTemplate jdbc){this.jdbc=jdbc;}
 record Line(long productId,int quantity){}
 record Quote(long totalCents){}
 @Transactional(readOnly=true) Quote quote(List<Line> lines){
 if(lines==null || lines.isEmpty() || lines.size()>100)throw bad();
 Map<Long,Integer> quantities=new TreeMap<>();
 for(Line line:lines){if(line==null||line.productId()<=0||line.quantity()<1||line.quantity()>100)throw bad(); quantities.merge(line.productId(),line.quantity(),Integer::sum);}
 long total=0;
 for(var e:quantities.entrySet()){
 if(e.getValue()>100)throw bad();
 var rows=jdbc.queryForList("SELECT price_cents,stock FROM product WHERE id=? AND active=true",e.getKey());
 if(rows.isEmpty() || ((Number)rows.getFirst().get("stock")).intValue()<e.getValue())throw new ResponseStatusException(HttpStatus.CONFLICT,"Product unavailable");
 total=Math.addExact(total,Math.multiplyExact(((Number)rows.getFirst().get("price_cents")).longValue(),e.getValue().longValue()));
 }
 return new Quote(total);
 }
 private ResponseStatusException bad(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid cart");}
}