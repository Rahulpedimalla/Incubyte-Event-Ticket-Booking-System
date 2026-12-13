package com.incubyte.eventbooking.service;
import com.incubyte.eventbooking.dto.Requests.*;
import com.incubyte.eventbooking.dto.Responses.Auth;
import com.incubyte.eventbooking.entity.*;
import com.incubyte.eventbooking.exception.ApiExceptions.BadRequest;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager manager; private final JwtService jwt;
 public AuthService(UserRepository u,PasswordEncoder e,AuthenticationManager m,JwtService j){users=u;encoder=e;manager=m;jwt=j;}
 @Transactional public Auth register(Register r){
  String email=r.email().trim().toLowerCase();if(users.existsByEmail(email))throw new BadRequest("Email is already registered.");
  User u=new User();u.setName(r.name().trim());u.setEmail(email);u.setPassword(encoder.encode(r.password()));u.setRole(Role.USER);
  return response(users.save(u));
 }
 public Auth login(Login r){String email=r.email().trim().toLowerCase();manager.authenticate(new UsernamePasswordAuthenticationToken(email,r.password()));return response(users.findByEmail(email).orElseThrow());}
 private Auth response(User u){return new Auth(jwt.create(u.getEmail(),u.getRole().name()),"Bearer",u.getId(),u.getName(),u.getEmail(),u.getRole().name());}
}
