package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "factories", indexes = {
        @Index(name = "idx_factory_name", columnList = "name")
})
public class Factory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column
    private String name;

    @Column
    private String address;

    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @ManyToMany(mappedBy = "factories")
    private Set<Product> products = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "factory_pictures", joinColumns = @JoinColumn(name = "factory_id"))
    @Column(name = "picture_path")
    private List<String> pictures;

    @Column
    private Boolean isOnline = false;

    @Column
    private LocalDateTime lastHeartbeat;

}
