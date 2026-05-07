package com.exemple.employe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Long> {

    // Recherche par département
    List<Employe> findByDepartement(String departement);

    // Recherche des employés avec salaire supérieur
    List<Employe> findBySalaireGreaterThan(double salaire);

}