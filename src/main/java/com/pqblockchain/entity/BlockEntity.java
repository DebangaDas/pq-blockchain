package com.pqblockchain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blocks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String currentHash;

    private String previousHash;

    @OneToOne
    @JoinColumn(name = "transaction_id")
    private TransactionEntity transaction;

    private LocalDateTime timestamp;
}