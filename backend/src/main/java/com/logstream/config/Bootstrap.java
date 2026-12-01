package com.logstream.config;
import com.logstream.model.AppUser; import com.logstream.repo.UserRepository;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class Bootstrap {
 @Bean CommandLineRunner seed(UserRepository users,PasswordEncoder encoder){return args->{
  if(users.findByEmail("admin@logstream.local").isEmpty()){AppUser u=new AppUser();u.email="admin@logstream.local";u.passwordHash=encoder.encode("LogStream@123");u.role="ADMIN";users.save(u);}
 };}
}
