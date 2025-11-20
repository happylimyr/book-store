package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.mapper.ClientDTOMapper;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository repository;

    @Mock
    private ClientDTOMapper mapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private ClientServiceImpl service;

    private Client client;
    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail("test@example.com");
        client.setName("John Doe");

        clientDTO = new ClientDTO();
        clientDTO.setEmail("test@example.com");
        clientDTO.setName("John Doe");


    }


    @Test
    void getClientByEmail_WhenClientExists_ShouldReturnClientDTO() {
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(client));
        when(mapper.toDto(client)).thenReturn(clientDTO);

        ClientDTO result = service.getClientByEmail("test@example.com");

        assertEquals("test@example.com", result.getEmail());
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());

    }

    @Test
    void updateClientByEmail_ShouldUpdateClient() {
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(client));
        clientDTO.setName("Updated Name");
        when(mapper.toDto(client)).thenReturn(clientDTO);
        when(repository.save(any(Client.class))).thenReturn(client);


        ClientDTO result = service.updateClientByEmail("test@example.com", clientDTO);

        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(repository).save(client);
    }

    @Test
    void checkIfExist_ShouldReturnTrue() {
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(client));

        boolean exists = service.isAlreadyExist("test@example.com");

        assertTrue(exists);

    }

    @Test
    void addClient_ShouldSaveClient() {
        clientDTO.setPassword("123456");

        client.setPassword(clientDTO.getPassword());

        when(mapper.toEntity(clientDTO)).thenReturn(client);
        when(passwordEncoder.encode("123456")).thenReturn("encodedPassword");
        when(repository.save(any(Client.class))).thenReturn(client);
        when(mapper.toDto(client)).thenReturn(clientDTO);

        ClientDTO result = service.addClient(clientDTO);

        assertNotNull(result);
        verify(passwordEncoder).encode("123456");
        verify(repository).save(client);
        verify(mapper).toDto(client);
    }


}