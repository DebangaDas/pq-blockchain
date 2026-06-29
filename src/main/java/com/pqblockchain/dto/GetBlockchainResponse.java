package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetBlockchainResponse {

    private Long blockId;

    private String previousHash;

    private String currentHash;

    private String sender;

    private String receiver;

    private Double amount;

    private String signature;

    private String timestamp;
}