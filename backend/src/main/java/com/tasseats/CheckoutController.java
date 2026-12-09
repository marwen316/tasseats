package com.tasseats;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
@RestController
class CheckoutController {
 private final OrderService orders;
 private final String key;
 private final String origin;
 CheckoutController(OrderService orders,@Value("${STRIPE_SECRET_KEY:}") String key,@Value("${SHOP_ORIGIN:https://tasseats-demo.onrender.com}") String origin){this.orders=orders;this.key=key;this.origin=origin;}
 record Request(@NotBlank @Email @Size(max=254) String email,@NotEmpty @Size(max=100) List<OrderService.Line> lines){}
 record Session(String url){}
 @PostMapping("/api/checkout") Session checkout(@Valid @RequestBody Request request){
  if(!key.startsWith("sk_test_"))throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Test payment not configured");
  long total=orders.quote(request.lines()).totalCents();
  if(total<50 || total>99999999)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid payment amount");
  var form=new LinkedMultiValueMap<String,String>();
  form.add("mode","payment");
  form.add("customer_email",request.email());
  form.add("success_url",origin+"/?checkout=returned");
  form.add("cancel_url",origin+"/?checkout=cancelled");
  form.add("line_items[0][price_data][currency]","eur");
  form.add("line_items[0][price_data][product_data][name]","TASSEATS - commande test");
  form.add("line_items[0][price_data][unit_amount]",Long.toString(total));
  form.add("line_items[0][quantity]","1");
  try{
   Session session=RestClient.create("https://api.stripe.com").post().uri("/v1/checkout/sessions").headers(h->h.setBearerAuth(key)).contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Session.class);
   if(session==null || session.url()==null)throw new IllegalStateException();
   return session;
  }catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Payment provider unavailable");}
 }
}
