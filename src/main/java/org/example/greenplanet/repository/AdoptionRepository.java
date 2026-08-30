package org.example.greenplanet.repository;



import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdoptionRepository extends JpaRepository<Adoption, Long> {

    List<Adoption> findByUser(User user);
}