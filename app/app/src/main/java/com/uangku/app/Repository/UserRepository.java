package com.uangku.app.Repository;

import com.uangku.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Query otomatis untuk mencari user berdasarkan username saat login
    Optional<User> findByUsername(String username);
}