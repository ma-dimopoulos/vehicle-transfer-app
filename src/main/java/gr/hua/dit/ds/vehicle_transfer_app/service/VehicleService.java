package gr.hua.dit.ds.vehicle_transfer_app.service;

import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;

import java.util.List;

public interface VehicleService {

    Vehicle findById(Long id); 
    List<Vehicle> findByActiveOwner(User owner);
    Vehicle addVehicle(Vehicle vehicle);
    void deleteVehicle(Long id, User currentUser); 
    void updateVehicle(Long id, String color, boolean mot, User currentUser);
    void validateVehicleForTransfer(Vehicle vehicle);
}