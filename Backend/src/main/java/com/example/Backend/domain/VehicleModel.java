package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "vehicle_models")
public class VehicleModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // npr. Caddy, Sprinter

    @ManyToOne
    @JoinColumn(name = "make_id")
    private VehicleMake make;
}