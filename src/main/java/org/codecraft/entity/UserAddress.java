package org.codecraft.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@Entity
@Table(name = "direccion_usuario", uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuario_tipo_direccion", columnNames = {"usuario_id", "tipo_direccion_id"})
})
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "direccion_usuario_id", nullable = false, updatable = false)
    private Long addressId;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long userId;

    // Reference to AddressType entity via foreign key column 'tipo_direccion_id'
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_direccion_id", nullable = false, updatable = false)
    private AddressType addressType;

    @Column(name = "calle", nullable = false, length = 100)
    private String street;

    @Column(name = "numero_exterior", nullable = false, length = 5)
    private String numberExterior;

    @Column(name = "numero_interior", nullable = false, length = 5)
    private String numberInterior;

    @Column(name = "colonia", nullable = false, length = 50)
    private String suburb;

    @Column(name = "ciudad", nullable = false, length = 50)
    private String city;

    @Column(name = "estado", nullable = false, length = 50)
    private String state;

    @Column(name = "codigo_postal", nullable = false, length = 5)
    private String zipCode;

    @Column(name = "pais", nullable = false, length = 50)
    private String country;

    // Coordenadas geográficas: precision 9, scale 6 => soporte hasta 3 dígitos enteros y 6 decimales
    @Column(name = "latitud", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitud", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}
