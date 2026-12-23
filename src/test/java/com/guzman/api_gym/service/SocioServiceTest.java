package com.guzman.api_gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.guzman.api_gym.dto.SocioRequest;
import com.guzman.api_gym.dto.SocioResponse;
import com.guzman.api_gym.entity.Socio;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.repository.SocioRepository;

@ExtendWith(MockitoExtension.class)   // activa Mockito en esta clase
class SocioServiceTest {

    @Mock
    private SocioRepository socioRepository;   // el falso

    @InjectMocks
    private SocioService socioService;         // el real, que recibe el falso

    private final SocioRequest request = new SocioRequest(
            "Ana", "Gómez", "ana@mail.com", "12345678", "3431234567");
    
    private Socio crearSocio(){
        return new Socio("Ana", "Gómez", "ana@mail.com", "12345678", "3431234567");
    }

    @Test
    void crear_cuandoElDniYaExiste_devuelveExceptionYNoGuarda() {
        // Arrange: dictamos la respuesta del repository
        when(socioRepository.existsByDni("12345678")).thenReturn(true);

        // Act + Assert
        assertThrows(RecursoDuplicadoException.class, () -> socioService.crear(request));

        // Assert: nunca se intentó guardar
        verify(socioRepository, never()).save(any());
    }

    @Test
    void crear_cuandoEmailYaExiste_devuelveExceptionYNoGuarda(){
        //Arrange
        when(socioRepository.existsByEmail("ana@mail.com")).thenReturn(true);

        //Act + Assert
        assertThrows(RecursoDuplicadoException.class,() -> socioService.crear(request));

        //Assert
        verify(socioRepository, never()).save(any());
    }
    
    @Test
    void crear_conDatosNuevos_guardaYDevuelveElSocio() {
        // Arrange: save devuelve el mismo socio que recibe
        when(socioRepository.save(any(Socio.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        SocioResponse response = socioService.crear(request);

        // Assert: el carnet tiene los datos de la ficha
        assertEquals(request.nombre(), response.nombre());
        assertEquals(request.apellido(), response.apellido());
        assertEquals(request.email(), response.email());
        assertEquals(request.dni(), response.dni());
        assertEquals(request.telefono(), response.telefono());
        assertTrue(response.activo());

        // Assert: se guardó una vez
        verify(socioRepository).save(any(Socio.class));
    }

    @Test
    void buscarPorId_cuandoIdExiste_devuelveDatosDelSocio(){
        //Arrange
        UUID id = UUID.randomUUID();
        Socio socio = crearSocio();
        when(socioRepository.findById(id)).thenReturn(Optional.of(socio));

        //Act
        SocioResponse response = socioService.buscarPorId(id);

        //Assert
        assertEquals(socio.getNombre(), response.nombre());
        assertEquals(socio.getApellido(), response.apellido());
        assertEquals(socio.getEmail(), response.email());
        assertEquals(socio.getDni(), response.dni());
        assertEquals(socio.getTelefono(), response.telefono());
        assertTrue(response.activo());

    }

    @Test
    void buscarPorId_cuandoIdNoExiste_devuelveException(){
        //Arrange
        UUID id = UUID.randomUUID();
        when(socioRepository.findById(id)).thenReturn(Optional.empty());

        //Act + Assert
        assertThrows(RecursoNoEncontradoException.class,() -> socioService.buscarPorId(id));
    }

    @Test
    void listarActivos_cuandoHaySociosActivos_devuelveListaConSusDatos(){
        //Arrange
        Socio socio = crearSocio();
        when(socioRepository.findByActivoTrue()).thenReturn(List.of(socio));

        //Act
        List<SocioResponse> responses = socioService.listarActivos();

        //Assert
        assertEquals(1,responses.size());
        SocioResponse response = responses.getFirst();
        assertEquals(socio.getNombre(), response.nombre());
        assertEquals(socio.getApellido(), response.apellido());
        assertEquals(socio.getEmail(), response.email());
        assertEquals(socio.getDni(), response.dni());
        assertEquals(socio.getTelefono(), response.telefono());
        assertTrue(response.activo());
    }

    @Test
    void darDeBaja_cuandoExiste_dejaActivoEnFalse(){
        //Arrange
        UUID id = UUID.randomUUID();
        Socio socio = crearSocio();
        when(socioRepository.findById(id)).thenReturn(Optional.of(socio));

        //Act
        socioService.darDeBaja(id);

        //Assert
        assertFalse(socio.isActivo());
    }

    @Test
    void reactivar_cuandoEstaInactivo_dejaActivoEnTrue(){
        //Arrange
        UUID id = UUID.randomUUID();
        Socio socio = crearSocio();
        socio.darDeBaja();
        when(socioRepository.findById(id)).thenReturn(Optional.of(socio));

        //Act
        socioService.reactivar(id);

        //Assert
        assertTrue(socio.isActivo());
    }
}
