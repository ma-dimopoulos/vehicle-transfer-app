package gr.hua.dit.ds.vehicle_transfer_app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Plate number is required")
    @Size(min = 6, max = 10, message = "Plate number must be between 6 and 10 characters")
    @Column(name = "plate_number", unique = true, nullable = false)
    private String plateNumber;

    @NotBlank(message = "Brand is required")
    @Size(max = 50, message = "Brand cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String brand;

    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String model;

    @NotBlank(message = "Please select a vehicle type")
    @Column(nullable = false, length = 50)
    private String type;

    @NotBlank(message = "Color is required")
    @Size(max = 30, message = "Color cannot exceed 30 characters")
    @Column(nullable = false, length = 30)
    private String color;

    @NotNull(message = "Year is required")
    @Min(value = 1950, message = "Year must be >= 1950")
    @Max(value = 2100, message = "Year must be <= 2100")
    @Column(nullable = false)
    private Integer year;

    @NotNull(message = "Please select MOT status")
    @Column(nullable = false)
    private Boolean mot; 

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    public String getDisplayName() {
        return brand + " " + model + " (" + plateNumber + ")";
    }
}