package org.example.greenplanet.entity;
 

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "growth_updates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrowthUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "adoption_id")
    private Adoption adoption;

    private Double height;

    private String description;

    private String photo;

    private LocalDate updateDate;
}