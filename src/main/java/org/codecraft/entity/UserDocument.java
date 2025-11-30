package org.codecraft.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@Entity
@Table(name = "usuario_documento")
public class UserDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_documento_id", nullable = false, updatable = false)
    private Long userDocumentId;

    @Column(name = "usuario_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_archivo_id", nullable = false, updatable = false)
    private FileType fileType;

    @Column(name = "url", nullable = false, length = 1024)
    private String url;

    @Column(name = "validado", nullable = false)
    private Boolean validated;

    @Column(name = "fecha_expiracion", nullable = true)
    private LocalDate dateExpiration;

    @Column(name = "activo", nullable = false)
    private Boolean active;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime dateUpdated;
}

