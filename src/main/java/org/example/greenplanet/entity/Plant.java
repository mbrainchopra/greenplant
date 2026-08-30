package org.example.greenplanet.entity;
 

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String scientificName;

    private String location;

    private String age;

    private String benefits;

    private String description;

    private Double adoptionAmount;

    private Double height;

    private String image;

    private String status;
}