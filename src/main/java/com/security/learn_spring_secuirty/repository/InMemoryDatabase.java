package com.security.learn_spring_secuirty.repository;

import com.security.learn_spring_secuirty.models.dao.User;
import com.security.learn_spring_secuirty.models.dao.UserInfo;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class InMemoryDatabase {
    private final PasswordEncoder passwordEncoder;
    public InMemoryDatabase(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    public List<User> getUsersFromDB() {
        List<User> users = List.of(
                new User("john_doe", passwordEncoder.encode("hello"), List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ), true, true, true, true, new UserInfo("john_doe","john_doe@gmail.com","1234567890","123 Main St, City, Country")),
                new User("jane_smith", passwordEncoder.encode("cat"), List.of(
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                ), true, true, true, true, new UserInfo("jane_smith","jane_smith@gmail.com","1234567890","123 Main St, City, Country")),
                new User("alice_jones", passwordEncoder.encode("dog"), List.of(
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                ), true, true, true, true, new UserInfo("alice_jones","alice_jones@gmail.com","1234567890","123 Main St, City, Country")),
                new User("bob_brown", passwordEncoder.encode("pink"), List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ), true, true, true, true, new UserInfo("bob_brown","bob_brown@gmail.com","1234567890","123 Main St, City, Country")),
                new User("charlie_black", passwordEncoder.encode("red"), List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ), true, true, true, true, new UserInfo("charlie_black","charlie_black@gmail.com","1234567890","123 Main St, City, Country")),
                new User("david_white", passwordEncoder.encode("color"), List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ), true, true, true, true, new UserInfo("david_white","david_white@gmail.com","1234567890","123 Main St, City, Country")),
                new User("eva_green", passwordEncoder.encode("black"), List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                ), true, true, true, true, new UserInfo("eva_green","eva_green@gmail.com","1234567890","123 Main St, City, Country"))
        );
        return users;
    }

    public User getUserByUsername(String username) {
        Optional<User> existingUser = getUsersFromDB().stream().filter(user -> user.getUsername().equals(username)).findFirst();
        if( existingUser.isPresent()) {
            return existingUser.get();
        } else {
           throw new UsernameNotFoundException("User not found: " + username);
        }
    }
    public Boolean checkIfUserExists(String username) {
        return getUsersFromDB().stream().anyMatch(user -> user.getUsername().equals(username));
    }
}
