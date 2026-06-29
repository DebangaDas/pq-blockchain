package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifyBlockchainResponse {

    private Long blockId;

    private String sender;

    private String receiver;

    private Double amount;

    private Boolean signatureValid;

    private Boolean hashValid;

}