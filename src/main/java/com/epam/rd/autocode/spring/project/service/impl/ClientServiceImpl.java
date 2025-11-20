package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.ClientDTOMapper;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ClientDTOMapper clientDTOMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository, ClientDTOMapper clientDTOMapper, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.clientDTOMapper = clientDTOMapper;
        this.passwordEncoder = passwordEncoder;
        log.info("ClientService initialized with dependencies");
    }

    @Override
    public List<ClientDTO> getAllClients() {
        List<ClientDTO> clientDTOS = clientRepository.findAll().stream()
                .map(clientDTOMapper::toDto)
                .toList();
        return clientDTOS;
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email: " + email + " not found"));
        return clientDTOMapper.toDto(client);
    }

    @Override
    @Transactional
    public ClientDTO updateClientByEmail(String email, ClientDTO clientDTO) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email: " + email + " not found"));

        clientDTOMapper.updateClient(clientDTO, client);

        log.debug("CLIENT OLD DATA:{}", clientDTO);

        if (clientDTO.getPassword() != null && !clientDTO.getPassword().isEmpty()) {
            client.setPassword(passwordEncoder.encode(clientDTO.getPassword()));
        }
        Client updated = clientRepository.save(client);
        log.debug("CLIENT NEW DATA:{}", updated);
        return clientDTOMapper.toDto(updated);
    }


    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        clientRepository.deleteByEmail(email);
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO clientDTO) {
        Client client = clientDTOMapper.toEntity(clientDTO);

        client.setPassword(passwordEncoder.encode(client.getPassword()));
        client.setBalance(BigDecimal.ZERO);
        client.setRole(Role.CUSTOMER);
        client.setAccountNonLocked(true);

        log.info("Creating new client: {}", client.getEmail());
        try {
            Client saved = clientRepository.save(client);
            log.info("Successfully created client: {}", saved);

            return clientDTOMapper.toDto(saved);
        } catch (Exception e) {
            log.error("something went wrong");
            throw e;
        }

    }

    @Override
    @Transactional
    public void lockAccount(String email) {
        log.info("Locking client account: {}", email);
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));
        client.setAccountNonLocked(false);
        Client updated = clientRepository.save(client);
        clientDTOMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void unlockAccount(String email) {
        log.info("Locking client account: {}", email);
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));
        client.setAccountNonLocked(true);
        Client updated = clientRepository.save(client);
        clientDTOMapper.toDto(updated);
    }

    @Override
    public boolean isAlreadyExist(String email) {
        return clientRepository.findByEmail(email).isPresent();
    }

    @Override
    @Transactional
    public void changeBalance(ClientDTO clientDTO, BigDecimal total) {
        Client client = clientRepository.findByEmail(clientDTO.getEmail()).orElseThrow();
        client.setBalance(client.getBalance().subtract(total));
    }
}
