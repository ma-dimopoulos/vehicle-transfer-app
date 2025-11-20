package gr.hua.dit.ds.vehicle_transfer_app.repository;

import org.springframework.stereotype.Repository;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

    Optional<User> findByUsername(String username); 
    Optional<User> findByVat(String vat); 
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByVat(String vat);
    boolean existsByEmail(String email);
    List<User> findByActiveTrue();
}