package com.incubyte.eventbooking.controller;
import com.incubyte.eventbooking.dto.Requests.*;
import com.incubyte.eventbooking.dto.Responses.Auth;
import com.incubyte.eventbooking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService service;public AuthController(AuthService s){service=s;}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public Auth register(@Valid @RequestBody Register r){return service.register(r);}
 @PostMapping("/login") public Auth login(@Valid @RequestBody Login r){return service.login(r);}
}
