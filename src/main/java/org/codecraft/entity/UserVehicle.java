package org.codecraft.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@Entity
@Table(name = "usuario_vehiculo", uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuario_tipo_vehiculo", columnNames = {"usuario_id", "tipo_vehiculo_id"})
})
public class UserVehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_vehiculo_id", nullable = false, updatable = false)
    private Long userVehicleId;

    @Column(name = "usuario_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_vehiculo_id", nullable = false, updatable = false)
    private VehicleType vehicleType;

    @Column(name = "activo", nullable = false)
    private Boolean active;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}
