package org.codecraft.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.UniqueConstraint;

@Data
@NoArgsConstructor
@Entity
@Table(name = "tienda", uniqueConstraints = {
        @UniqueConstraint(name = "uk_store_admin", columnNames = {"admin_id"})
})
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tienda_id", nullable = false, updatable = false)
    private Long storeId;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Column(name = "nombre", nullable = false, length = 50)
    private String name;

    @Column(name = "telefono", nullable = true, length = 10)
    private String phone;

    @Column(name = "email", nullable = true, length = 50)
    private String email;

    @Column(name = "descripcion", nullable = true, length = 100)
    private String description;

    @Column(name = "activo", nullable = false)
    private Boolean active;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}
