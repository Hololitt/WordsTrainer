package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.Config.CustomUserDetails;
import com.hololitt.WordsTrainer.models.User;
import com.hololitt.WordsTrainer.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails customUserDetails) {

            return User.builder()
                    .id(customUserDetails.getId())
                    .name(customUserDetails.getUsername())
                    .email(customUserDetails.getEmail())
                    .password(customUserDetails.getPassword())
                    .registrationDate(customUserDetails.getRegistrationDate())
                    .build();
        }

        throw new EntityNotFoundException("User not found");
    }
public List<User> findAll(){
        return userRepository.findAll();
}
    public void saveUser(User user){
String encodedPassword = passwordEncoder.encode(user.getPassword());
user.setPassword(encodedPassword);
        userRepository.save(user);
    }
    public void updateUser(User updatedUser){
        userRepository.save(updatedUser);
    }

    public User findUserByUsername(String username){
        return userRepository.findByName(username);
    }
    public boolean isUserExists(String username){
       return userRepository.existsByName(username);
    }
}
