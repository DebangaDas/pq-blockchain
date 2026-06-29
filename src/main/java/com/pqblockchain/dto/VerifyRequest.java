package com.pqblockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class VerifyRequest {

    private String message;
    private String signature;
    private String senderPublicKey;
}
