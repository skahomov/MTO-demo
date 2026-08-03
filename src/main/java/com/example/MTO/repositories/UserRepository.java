package com.example.MTO.repositories;

import com.example.MTO.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {


    @Query(value = "SELECT id, display_name, email, password FROM public.nc_users_v2 JOIN public.nc_base_users_v2 ON id = fk_user_id " +
            "WHERE email = :email", nativeQuery = true)
    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);
}
