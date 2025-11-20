package gr.hua.dit.ds.vehicle_transfer_app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username cannot be empty.")
    @Size(min = 4, max = 20, message = "Username should be between 4 and 20 characters.")
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "Password cannot be empty.")
    @Size(min = 6, message = "Password should be greater than 6 characters.")
    @Column(nullable = false)
    private String password;

    @Email(message = "Please enter a valid email address.")
    @NotBlank(message = "Email cannot be empty.")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "First name cannot be empty.")
    @Size(min = 2, max = 50, message = "First name should be atleast 2 characters.")
    @Column(name = "first_name")
    private String firstName;

    @NotBlank(message = "Last name cannot be empty.")
    @Size(min = 2, max = 50, message = "Last name should be atleast 2 characters.")
    @Column(name = "last_name")
    private String lastName;

    @NotBlank(message = "VAT identification number cannot be empty.")
    @Size(min = 9,max = 9, message = "VAT identification number should be 9 digits.")
    @Column(unique = true, nullable = false, length = 9)
    private String vat;  

    @Builder.Default
    private boolean enabled = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    // One user can have many roles
    // One role belong to multiple users
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    // One user can be owner to multiple vehicles
    // One vehicle should have one owner 
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Vehicle> vehicles = new HashSet<>();

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        vehicle.setOwner(this);
    }

    public void removeVehicle(Vehicle vehicle) {
        vehicles.remove(vehicle);
        vehicle.setOwner(null);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}