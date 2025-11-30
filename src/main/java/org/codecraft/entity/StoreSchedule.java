package org.codecraft.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Check;
import jakarta.persistence.UniqueConstraint;

@Check(constraints = "intervalo_id IN (1,2)")
@Data
@NoArgsConstructor
@Entity
@Table(name = "tienda_horario", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tienda_intervalo_dia", columnNames = {"dia","intervalo_id","tienda_id"})
})
public class StoreSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tienda_horario_id", nullable = false, updatable = false)
    private Long storeScheduleId;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tienda_id", nullable = false, updatable = false)
    private Store store;

    // 'dia' en la BD: representar día de la semana (0=domingo o 1=lunes según convención). Usamos Integer.
    @Column(name = "dia", nullable = false)
    private Integer day;

    @Column(name = "intervalo_id", nullable = false)
    private Long intervalId;

    @Column(name = "hora_abierto", nullable = false)
    private LocalTime openTime;

    @Column(name = "hora_cerrado", nullable = false)
    private LocalTime closeTime;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}
