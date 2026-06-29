package com.pqblockchain.entity;

import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Lob;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String signaturePublicKey;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String signaturePrivateKey;

    private LocalDateTime createdAt;
}
