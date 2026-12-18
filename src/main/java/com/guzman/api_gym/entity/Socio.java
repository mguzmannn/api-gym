package com.guzman.api_gym.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "socios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Socio {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @Column(nullable = false, name = "nombre", length = 60)
    private String nombre;

    @Setter
    @Column(nullable = false, name = "apellido", length = 60)
    private String apellido;

    @Setter
    @Column(nullable = false, unique = true, name = "email", length = 120)
    private String email;

    @Setter
    @Column(name = "telefono", length = 25)
    private String telefono;

    @Column(nullable = false, unique = true, updatable = false, name = "dni", length = 15)
    private String dni;

    @Column(nullable = false, updatable = false, name = "fecha_alta")
    private LocalDateTime fechaAlta;

    @Column(nullable = false, name = "activo")
    private boolean activo = true;

    public Socio(String nombre, String apellido, String email, String dni, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.dni = dni;
        this.telefono = telefono;
    }

    public void darDeBaja() {
        this.activo = false;
    }

    public void reactivar() {
        this.activo = true;
    }

    @PrePersist
    protected void onCreate() {
        this.fechaAlta = LocalDateTime.now();
    }
}
