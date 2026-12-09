package com.tasseats;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
@RestController
class CsrfController {
 @GetMapping("/api/admin/csrf") CsrfToken token(CsrfToken token){return token;}
}