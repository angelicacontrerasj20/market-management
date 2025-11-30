package org.codecraft.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@Entity
@Table(name = "tienda_horario_excepcion")
public class StoreScheduleException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tienda_horario_excepcion_id", nullable = false, updatable = false)
    private Long storeScheduleExceptionId;

    @Column(name = "tienda_id", nullable = false)
    private Long storeId;

    @Column(name = "fecha", nullable = false)
    private LocalDate date;

    @Column(name = "es_cerrado", nullable = false)
    private Boolean closed;

    @Column(name = "hora_abierto", nullable = true)
    private LocalTime openTime;

    @Column(name = "hora_cerrado", nullable = true)
    private LocalTime closeTime;

    @Column(name = "razon", nullable = true, length = 50)
    private String reason;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}

