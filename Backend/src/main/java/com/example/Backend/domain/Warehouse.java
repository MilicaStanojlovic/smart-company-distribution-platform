package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@Table(name = "warehouses")
public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    // Veza na lokaciju (država, grad, lat, lon)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;
    @Column(name = "is_online")
    private Boolean isOnline = false;

    @Column(name = "last_heartbeat")
    private LocalDateTime lastHeartbeat;
    // Slike magacina – imena fajlova ili putanje (isti pristup kao kod Company)
    @ElementCollection
    @CollectionTable(name = "warehouse_pictures",
            joinColumns = @JoinColumn(name = "warehouse_id"))
    @Column(name = "picture_path")
    private List<String> pictures = new ArrayList<>();

    // Sektori magacina
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WarehouseSector> sectors = new ArrayList<>();
}
