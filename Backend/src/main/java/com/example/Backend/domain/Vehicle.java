package com.example.Backend.domain;

import com.example.Backend.domain.enums.VehicleStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(unique = true, nullable = false)
    private String licensePlate;

    @ManyToOne
    @JoinColumn(name = "model_id", nullable = false)
    private VehicleModel model;

    private Double maxWeight;

    @ElementCollection
    @CollectionTable(name = "vehicle_pictures", joinColumns = @JoinColumn(name = "vehicle_id"))
    @Column(name = "picture_path")
    private List<String> pictures;

    // --- PODACI KOJE AŽURIRA SIMULATOR ---

    // Poslednja poznata lokacija (čuvamo u SQL bazi samo poslednju)
    private Double currentLatitude;
    private Double currentLongitude;

    // Kada se vozilo poslednji put "javilo" (za heart-beat proveru)
    private LocalDateTime lastHeartbeat;

    private VehicleStatus vehicleStatus;

    // 2. TEHNIČKI STATUS (Ažurira Sistem/Simulator)
    // Ovo služi isključivo za zahtev 4. (Heartbeat) i bonus grafikone dostupnosti
    // Ako simulator ne pošalje signal 60 sekundi, ovo postaje false.
    private Boolean isOnline = false;

    // Opciono: Detaljniji opis stanja ako je na servisu
    private String statusNote;
}