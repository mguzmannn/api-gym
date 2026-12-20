package com.guzman.api_gym.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_socio", nullable = false)
    private Socio socio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_clase", nullable = false)
    private Clase clase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "estado")
    private EstadoReserva estado;

    @Column(nullable = false, updatable = false, name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_confirmacion")
    private LocalDateTime fechaConfirmacion;

    @Column(name = "penalizacion_aplicada", precision = 10, scale = 2)
    private BigDecimal penalizacionAplicada;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    public Reserva(Socio socio, Clase clase) {
        this.socio = socio;
        this.clase = clase;
        this.estado = EstadoReserva.PENDIENTE;
    }

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }

    public void confirmar(LocalDateTime ahora) {
        this.estado = this.estado.getState().confirmar();
        this.fechaConfirmacion = ahora;
    }

    public void cancelar(LocalDateTime ahora, BigDecimal penalizacion){
        this.estado = this.estado.getState().cancelar();
        this.fechaCancelacion = ahora;
        this.penalizacionAplicada = penalizacion;
    }
}
