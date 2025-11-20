package gr.hua.dit.ds.vehicle_transfer_app.repository;

import org.springframework.stereotype.Repository;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
    boolean existsByName(String name);
}