package com.company.Auth_Service.repository;

import com.company.Auth_Service.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, String> {


    Optional<Client> findById(String id);
    Optional<Client> findByClientId(String clientId);
}
