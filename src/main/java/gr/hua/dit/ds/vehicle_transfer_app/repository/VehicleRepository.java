package gr.hua.dit.ds.vehicle_transfer_app.repository;

import org.springframework.stereotype.Repository;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>{

    Optional<Vehicle> findByPlateNumber(String plateNumber); 
    List<Vehicle> findByOwner(User owner);
    List<Vehicle> findByOwnerAndActiveTrue(User owner);
    boolean existsByPlateNumber(String plateNumber);
}