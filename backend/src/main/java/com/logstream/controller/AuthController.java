package com.logstream.controller;
import com.logstream.repo.UserRepository; import com.logstream.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 @PostMapping("/login") public Map<String,Object> login(@RequestBody Map<String,String> body){
  var u=users.findByEmail(body.getOrDefault("email","")).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid credentials"));
  if(!encoder.matches(body.getOrDefault("password",""),u.passwordHash)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid credentials");
  return Map.of("token",jwt.generate(u.email,u.role),"email",u.email,"role",u.role);
 }
}
