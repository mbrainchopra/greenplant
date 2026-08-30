package org.example.greenplanet.repository;


import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.GrowthUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrowthUpdateRepository extends JpaRepository<GrowthUpdate, Long> {

    List<GrowthUpdate> findByAdoptionOrderByUpdateDateDesc(Adoption adoption);
}