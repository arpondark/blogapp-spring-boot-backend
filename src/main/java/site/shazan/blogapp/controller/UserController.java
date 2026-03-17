package site.shazan.blogapp.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import site.shazan.blogapp.dtos.UserRequest;
import site.shazan.blogapp.dtos.UserResponseDto;
import site.shazan.blogapp.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUser() {
       return new  ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);

    }

    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody UserRequest userRequest) {
        userService.addUser(userRequest);
        return ResponseEntity.ok("Added Successfully");
    }
}
