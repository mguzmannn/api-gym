package com.guzman.api_gym.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clases")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @Column(nullable = false, length = 60)
    private String nombre;

    @Setter
    @Column(nullable = false, length = 60)
    private String instructor;

    @Setter
    @Column(name = "fecha_hora_inicio", nullable = false)
    private LocalDateTime fechaHoraInicio;

    @Setter
    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Setter
    @Column(name = "cupo_maximo", nullable = false)
    private Integer cupoMaximo;

    @Column(nullable = false)
    private boolean activa = true;

    public Clase(String nombre, String instructor, LocalDateTime fechaHoraInicio,
                 Integer duracionMinutos, Integer cupoMaximo) {
        this.nombre = nombre;
        this.instructor = instructor;
        this.fechaHoraInicio = fechaHoraInicio;
        this.duracionMinutos = duracionMinutos;
        this.cupoMaximo = cupoMaximo;
    }

    public void desactivar() {
        this.activa = false;
    }

    public void activar() {
        this.activa = true;
    }
}
